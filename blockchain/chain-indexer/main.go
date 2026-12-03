package main

import (
	"database/sql"
	"encoding/json"
	"fmt"
	"io"
	"math/big"
	"net/http"
	"os"
	"strconv"
	"strings"
	"time"

	_ "github.com/lib/pq" // PostgreSQL 驱动
)

const rpcURL = "https://ethereum.publicnode.com"

// 全局数据库连接，HTTP handler 和 ingestLoop 都用它
var db *sql.DB

// ---- JSON-RPC 请求/响应结构 ----

type rpcRequest struct {
	Jsonrpc string        `json:"jsonrpc"`
	Method  string        `json:"method"`
	Params  []interface{} `json:"params"`
	Id      int           `json:"id"`
}

type blockNumberResp struct {
	Result string `json:"result"`
}

type blockHeadResp struct {
	Result struct {
		Number    string `json:"number"`
		Timestamp string `json:"timestamp"`
	} `json:"result"`
}

type ethLog struct {
	Address         string   `json:"address"`
	Topics          []string `json:"topics"`
	Data            string   `json:"data"`
	TransactionHash string   `json:"transactionHash"`
	LogIndex        string   `json:"logIndex"`
}

type logsResp struct {
	Result []ethLog `json:"result"`
}

// Transfer 事件签名哈希（全网固定）
const transferTopic = "0xddf252ad1be2c89b69c2b068fc378daa952ba7f163c4a11628f55a4df523b3ef"

// 常见 token 地址（小写）-> 符号
var tokenSymbols = map[string]string{
	"0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48": "USDC",
	"0xc02aaa39b223fe8d0a0e5c4f27ead9083c756cc2": "WETH",
	"0xdac17f958d2ee523a2206206994597c13d831ec7": "USDT",
	"0x2260fac5e5542a773aa44fbcfedf7c193bc2c599": "WBTC",
}

// TransferRow 对应一行转账记录，转成 JSON 返回给调用方
type TransferRow struct {
	ID           int64  `json:"id"`
	BlockNumber  int64  `json:"block_number"`
	TokenAddress string `json:"token_address"`
	TokenSymbol  string `json:"token_symbol"`
	FromAddr     string `json:"from_addr"`
	ToAddr       string `json:"to_addr"`
	ValueRaw     string `json:"value_raw"`
	TxHash       string `json:"tx_hash"`
	LogIndex     int64  `json:"log_index"`
	BlockTime    string `json:"block_time"`
}

// rpcCall：发一次 JSON-RPC 请求，返回响应字节
func rpcCall(url string, method string, params []interface{}) ([]byte, error) {
	req := rpcRequest{Jsonrpc: "2.0", Method: method, Params: params, Id: 1}
	body, _ := json.Marshal(req)
	resp, err := http.Post(url, "application/json", strings.NewReader(string(body)))
	if err != nil {
		return nil, err
	}
	defer resp.Body.Close()
	return io.ReadAll(resp.Body)
}

func addrFromTopic(topic string) string {
	if len(topic) >= 66 {
		return "0x" + topic[len(topic)-40:]
	}
	return topic
}

// fetchLatestBlockNum：拿当前最新区块号
func fetchLatestBlockNum(url string) int64 {
	b, err := rpcCall(url, "eth_blockNumber", []interface{}{})
	if err != nil {
		return 0
	}
	var r blockNumberResp
	json.Unmarshal(b, &r)
	n, _ := strconv.ParseInt(r.Result, 0, 64)
	return n
}

// fetchBlockTime：拿某区块的出块时间
func fetchBlockTime(url string, blockNum int64) time.Time {
	hex := fmt.Sprintf("0x%x", blockNum)
	b, err := rpcCall(url, "eth_getBlockByNumber", []interface{}{hex, false})
	if err != nil {
		return time.Now()
	}
	var r blockHeadResp
	json.Unmarshal(b, &r)
	ts, _ := strconv.ParseInt(r.Result.Timestamp, 0, 64)
	return time.Unix(ts, 0)
}

// ingestBlock：抓单个区块的 Transfer 日志并入库，返回实际存入条数
func ingestBlock(url string, blockNum int64) (int, error) {
	blockTime := fetchBlockTime(url, blockNum)
	hexBlock := fmt.Sprintf("0x%x", blockNum)
	b, err := rpcCall(url, "eth_getLogs", []interface{}{
		map[string]interface{}{
			"fromBlock": hexBlock,
			"toBlock":   hexBlock,
			"topics":    []string{transferTopic},
		},
	})
	if err != nil {
		return 0, err
	}
	var lr logsResp
	if err := json.Unmarshal(b, &lr); err != nil {
		return 0, err
	}
	if len(lr.Result) == 0 {
		return 0, nil
	}

	tx, err := db.Begin()
	if err != nil {
		return 0, err
	}
	defer func() {
		if tx != nil {
			tx.Rollback()
		}
	}()

	stmt, err := tx.Prepare(`INSERT INTO transfers
		(block_number, token_address, token_symbol, from_addr, to_addr, value_raw, tx_hash, log_index, block_time)
		VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9)
		ON CONFLICT (tx_hash, log_index) DO NOTHING`)
	if err != nil {
		return 0, err
	}
	defer stmt.Close()

	saved := 0
	for _, log := range lr.Result {
		if len(log.Topics) < 3 {
			continue
		}
		symbol := tokenSymbols[strings.ToLower(log.Address)]
		from := addrFromTopic(log.Topics[1])
		to := addrFromTopic(log.Topics[2])
		value := new(big.Int)
		value.SetString(log.Data[2:], 16)
		logIdx, _ := strconv.ParseInt(log.LogIndex, 0, 64)

		res, err := stmt.Exec(blockNum, strings.ToLower(log.Address), symbol, from, to, value.String(), log.TransactionHash, logIdx, blockTime)
		if err != nil {
			continue
		}
		ra, _ := res.RowsAffected()
		saved += int(ra)
	}

	if err := tx.Commit(); err != nil {
		return 0, err
	}
	tx = nil
	return saved, nil
}

// ingestLoop：后台循环，持续抓新区块
func ingestLoop() {
	last := fetchLatestBlockNum(rpcURL)
	fmt.Printf("ingester: 从区块 %d 开始跟踪\n", last)
	for {
		latest := fetchLatestBlockNum(rpcURL)
		for b := last + 1; b <= latest; b++ {
			n, err := ingestBlock(rpcURL, b)
			if err != nil {
				fmt.Printf("ingester: 抓取区块 %d 失败: %v\n", b, err)
				break
			}
			if n > 0 {
				fmt.Printf("ingester: 区块 %d 存入 %d 笔\n", b, n)
			}
		}
		last = latest
		time.Sleep(10 * time.Second) // 每 10 秒查一次有没有新区块
	}
}

// handleTransfers：处理 /api/transfers?address=0x...&limit=50
func handleTransfers(w http.ResponseWriter, r *http.Request) {
	addr := strings.ToLower(r.URL.Query().Get("address"))
	if addr == "" {
		http.Error(w, `{"error":"missing address param"}`, http.StatusBadRequest)
		return
	}
	limit := 50
	if l := r.URL.Query().Get("limit"); l != "" {
		if n, err := strconv.Atoi(l); err == nil && n > 0 && n <= 500 {
			limit = n
		}
	}

	rows, err := db.Query(`SELECT id, block_number, token_address, token_symbol, from_addr, to_addr,
		value_raw::text, tx_hash, log_index, to_char(block_time, 'YYYY-MM-DD HH24:MI:SS')
		FROM transfers
		WHERE from_addr = $1 OR to_addr = $1
		ORDER BY block_number DESC, log_index DESC
		LIMIT $2`, addr, limit)
	if err != nil {
		http.Error(w, `{"error":"query failed"}`, http.StatusInternalServerError)
		fmt.Println("查询失败:", err)
		return
	}
	defer rows.Close()

	list := []TransferRow{}
	for rows.Next() {
		var t TransferRow
		if err := rows.Scan(&t.ID, &t.BlockNumber, &t.TokenAddress, &t.TokenSymbol,
			&t.FromAddr, &t.ToAddr, &t.ValueRaw, &t.TxHash, &t.LogIndex, &t.BlockTime); err != nil {
			continue
		}
		list = append(list, t)
	}

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(list)
}

func main() {
	// 数据库密码从环境变量读，不硬编码
	dbPassword := os.Getenv("DB_PASSWORD")
	if dbPassword == "" {
		fmt.Println("提示: 未设 DB_PASSWORD 环境变量，用默认 postgres")
		dbPassword = "postgres"
	}
	dsn := fmt.Sprintf("host=localhost port=5432 user=postgres password=%s dbname=chain_indexer sslmode=disable", dbPassword)

	var err error
	db, err = sql.Open("postgres", dsn)
	if err != nil {
		fmt.Println("打开数据库失败:", err)
		return
	}
	defer db.Close()
	if err := db.Ping(); err != nil {
		fmt.Println("连不上数据库:", err)
		return
	}
	fmt.Println("数据库连接: OK")

	http.HandleFunc("/api/transfers", handleTransfers)
	http.HandleFunc("/", func(w http.ResponseWriter, r *http.Request) {
		fmt.Fprintln(w, "chain indexer api. try /api/transfers?address=0x...")
	})

	go ingestLoop() // 启动后台自动抓取（goroutine，和 HTTP 服务并行跑）

	fmt.Println("API 服务启动: http://localhost:8080")
	fmt.Println("后台自动抓取已启动（每 10 秒查一次新区块）")
	fmt.Println("按 Ctrl+C 停止")
	http.ListenAndServe(":8080", nil) // 主线程守着 HTTP 服务
}
