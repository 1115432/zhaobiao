$lr = Invoke-RestMethod -Uri "http://localhost:8081/login" -Method Post -ContentType "application/json" -Body '{"username":"admin","password":"admin123"}'
$t = $lr.token
$resp = Invoke-RestMethod -Uri "http://localhost:8081/ai/parse/list?pageNum=1&pageSize=25" -Headers @{Authorization="Bearer $t"}
$out = ""
foreach ($row in $resp.rows) {
    $out += "$($row.id) | $($row.fileName) | $($row.parseStatus)`n"
}
Out-File -FilePath "e:\Code\bid_cost\parse_list.txt" -InputObject $out -Encoding utf8
