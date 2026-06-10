@echo off
setlocal

cd /d "%~dp0"

echo [pytest] Installing dependencies...
pip install -r requirements.txt -q

echo [pytest] Running tests against RuoYi backend...
pytest %*

endlocal
