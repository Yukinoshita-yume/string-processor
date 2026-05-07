# String Processor – 阿里云函数计算 (FC)

Java 11 实现的字符串处理器，支持 12 种转换，输出 JSON 或 XML。

## API 参考

**触发器 URL (部署后获得)**  
`https://<account-id>.<region>.fc.aliyuncs.com/2016-08-15/proxy/<service>/<function>/`

**查询参数**  
| 参数     | 可选值          | 默认   |
|----------|----------------|--------|
| `format` | `json` / `xml` | `json` |

**请求体 (JSON)**
```json
{ "input": "The quick brown fox jumped over the lazy dog" }