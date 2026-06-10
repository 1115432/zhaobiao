$lr = Invoke-RestMethod -Uri "http://localhost:8081/login" -Method Post -ContentType "application/json" -Body '{"username":"admin","password":"admin123"}'
$t = $lr.token
$resp = Invoke-RestMethod -Uri "http://localhost:8081/ai-assistant/parse/322547763818532864" -Headers @{Authorization="Bearer $t"}
$raw = $resp.data.rawAiResponse | ConvertFrom-Json
"=== RISK ITEMS ===" | Out-File "e:\Code\bid_cost\full_parse.txt" -Encoding utf8
$raw.riskItems | ConvertTo-Json -Depth 5 | Out-File "e:\Code\bid_cost\full_parse.txt" -Append -Encoding utf8
"=== HISTORY COMPARE ===" | Out-File "e:\Code\bid_cost\full_parse.txt" -Append -Encoding utf8
$raw.historyCompare | ConvertTo-Json -Depth 5 | Out-File "e:\Code\bid_cost\full_parse.txt" -Append -Encoding utf8
"=== REQUIRED DOCS ===" | Out-File "e:\Code\bid_cost\full_parse.txt" -Append -Encoding utf8
$raw.requiredDocs | ConvertTo-Json -Depth 5 | Out-File "e:\Code\bid_cost\full_parse.txt" -Append -Encoding utf8
