$lr = Invoke-RestMethod -Uri "http://localhost:8081/login" -Method Post -ContentType "application/json" -Body '{"username":"admin","password":"admin123"}'
$t = $lr.token
$resp = Invoke-RestMethod -Uri "http://localhost:8081/ai-assistant/parse/list?pageNum=1&pageSize=5" -Headers @{Authorization="Bearer $t"}
$resp | ConvertTo-Json -Depth 3 | Out-File -FilePath "e:\Code\bid_cost\parse_debug.txt" -Encoding utf8
