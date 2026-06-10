$lr = Invoke-RestMethod -Uri "http://localhost:8081/login" -Method Post -ContentType "application/json" -Body '{"username":"admin","password":"admin123"}'
$t = $lr.token

# Reset parse status to 'pending' for the 青海国焱 file (has real content)
$body = @{parseStatus = "pending"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8081/ai-assistant/parse/322547763818532864" -Method Put -ContentType "application/json" -Headers @{Authorization="Bearer $t"} -Body $body | ConvertTo-Json | Out-File "e:\Code\bid_cost\reset_result.txt" -Encoding utf8
