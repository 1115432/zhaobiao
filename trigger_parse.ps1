$lr = Invoke-RestMethod -Uri "http://localhost:8081/login" -Method Post -ContentType "application/json" -Body '{"username":"admin","password":"admin123"}'
$t = $lr.token

# Trigger real AI parse for 青海国焱 file
$resp = Invoke-RestMethod -Uri "http://localhost:8081/ai-assistant/parse/322547763818532864/execute" -Method Post -ContentType "application/json" -Headers @{Authorization="Bearer $t"} -TimeoutSec 180
$resp | ConvertTo-Json -Depth 5 | Out-File "e:\Code\bid_cost\parse_execute_result.txt" -Encoding utf8
