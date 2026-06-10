"""若依接口测试环境配置，可通过环境变量覆盖。"""

import os

BASE_URL = os.getenv("RUOYI_BASE_URL", "http://localhost:8081")
USERNAME = os.getenv("RUOYI_USERNAME", "admin")
PASSWORD = os.getenv("RUOYI_PASSWORD", "admin123")
REQUEST_TIMEOUT = int(os.getenv("RUOYI_REQUEST_TIMEOUT", "30"))
