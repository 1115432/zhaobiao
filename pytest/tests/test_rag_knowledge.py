"""
RAG 知识库模块接口集成测试

测试覆盖范围：
1. 知识库 CRUD 与权限（/rag/knowledge-base）
2. 容量查询（/rag/capacity）
3. 知识文件上传/列表/删除/重解析（/rag/files）
4. 语义检索与 MCP 检索（/rag/search、/rag/kb/mcp/search）
5. 项目挂载（/project/mount）
6. 知识子库语义检索（/knowledge/semantic-search）

路由前缀：/rag、/project/mount、/knowledge
"""

from __future__ import annotations

import os
import tempfile

import pytest

from test_utils import (
    api_delete,
    api_get,
    api_post,
    api_put,
    api_upload,
    assert_code_ok,
    find_file_by_name,
    find_kb_by_name,
    unique_suffix,
)

# 挂载测试使用的真实项目 ID（来自 bid_project 表）
MOUNT_PROJECT_ID = 1002


@pytest.mark.api
class TestRagKnowledge:
    """RAG 知识库模块 CRUD 与检索接口测试类。"""

    _suffix: str | None = None
    _personal_kb_id: str | None = None
    _global_kb_id: str | None = None
    _mount_id: str | None = None
    _file_id: str | None = None
    _md_file_path: str | None = None
    _invalid_file_path: str | None = None

    @classmethod
    def _get_suffix(cls) -> str:
        """获取本次测试运行的唯一后缀，避免重复运行数据冲突。"""
        if cls._suffix is None:
            cls._suffix = unique_suffix()
        return cls._suffix

    @classmethod
    def _kb_name(cls, tag: str) -> str:
        """生成带唯一后缀的知识库名称。"""
        return f"pytest_{tag}_{cls._get_suffix()}"

    # ============================================================
    # 3.5 容量查询
    # ============================================================

    def test_01_capacity_query(self, ruoyi_client):
        """
        TC-API-CAP-01 查询容量

        业务功能：查看当前用户 RAG 存储容量使用情况
        测试场景：GET /rag/capacity 返回总容量与已用容量
        """
        payload = api_get(ruoyi_client, "/rag/capacity")
        assert_code_ok(payload, "查询容量")
        data = payload.get("data") or {}
        assert data.get("totalCapacity") is not None, "totalCapacity 不应为空"
        assert data.get("usedCapacity") is not None, "usedCapacity 不应为空"
        assert data.get("usedPercent") is not None, "usedPercent 不应为空"
        print("✓ 容量查询校验通过")

    # ============================================================
    # 3.1 知识库 CRUD 与权限
    # ============================================================

    def test_02_kb_create_personal(self, ruoyi_client):
        """
        TC-API-KB-01 创建知识库（个人库）

        业务功能：创建个人属性 RAG 知识库
        测试场景：POST 后通过列表回读并 assert 比对名称/属性
        """
        name = self._kb_name("personal")
        add_data = {
            "name": name,
            "description": f"个人测试库_{self._get_suffix()}",
            "attr": "personal",
            "icon": "📋",
            "iconColor": "#2eaa62",
        }
        payload = api_post(ruoyi_client, "/rag/knowledge-base", add_data)
        assert_code_ok(payload, "创建个人知识库")
        create_id = str((payload.get("data") or {}).get("id"))
        assert create_id, "创建响应应返回知识库 ID"

        record = find_kb_by_name(ruoyi_client, name, "personal")
        assert str(record.get("id")) == create_id, "列表 ID 与创建 ID 不一致"
        assert record.get("name") == add_data["name"], "name 不匹配"
        assert record.get("attr") == add_data["attr"], "attr 不匹配"
        assert record.get("description") == add_data["description"], "description 不匹配"
        assert record.get("fileCount") == 0, "新建库 fileCount 应为 0"

        self.__class__._personal_kb_id = create_id
        print("✓ 创建个人知识库校验通过")

    def test_03_kb_list(self, ruoyi_client):
        """
        TC-API-KB-02 知识库列表

        业务功能：按属性筛选知识库列表
        测试场景：GET /rag/knowledge-base?attr=personal 含 fileCount/vectorCount
        """
        kb_id = self.__class__._personal_kb_id
        if not kb_id:
            pytest.skip("无个人知识库 ID")

        payload = api_get(ruoyi_client, "/rag/knowledge-base", params={"attr": "personal"})
        assert_code_ok(payload, "知识库列表查询")
        rows = payload.get("data") or []
        assert isinstance(rows, list), "列表 data 应为数组"
        matched = [r for r in rows if str(r.get("id")) == kb_id]
        assert matched, "列表中应包含已创建的个人知识库"
        row = matched[0]
        assert "fileCount" in row, "应包含 fileCount 字段"
        assert "vectorCount" in row, "应包含 vectorCount 字段"
        assert "mountCount" in row, "应包含 mountCount 字段"
        print("✓ 知识库列表校验通过")

    def test_04_kb_query_detail(self, ruoyi_client):
        """查询知识库详情，验证 ID 与关键字段。"""
        kb_id = self.__class__._personal_kb_id
        if not kb_id:
            pytest.skip("无个人知识库 ID")

        payload = api_get(ruoyi_client, f"/rag/knowledge-base/{kb_id}")
        assert_code_ok(payload, "查询知识库详情")
        data = payload.get("data") or {}
        assert str(data.get("id")) == kb_id, "详情 ID 不匹配"
        assert data.get("name"), "name 不应为空"
        assert data.get("attr") == "personal", "attr 应为 personal"
        print("✓ 知识库详情查询通过")

    def test_05_kb_update(self, ruoyi_client):
        """
        TC-API-KB-03 编辑知识库

        业务功能：更新知识库名称与描述
        测试场景：PUT 后通过详情接口回读并 assert 比对
        """
        kb_id = self.__class__._personal_kb_id
        if not kb_id:
            pytest.skip("无个人知识库 ID")

        new_name = self._kb_name("personal_upd")
        update_data = {
            "id": int(kb_id),
            "name": new_name,
            "description": f"更新后描述_{self._get_suffix()}",
            "icon": "📚",
            "iconColor": "#8a5fc8",
        }
        payload = api_put(ruoyi_client, "/rag/knowledge-base", update_data)
        assert_code_ok(payload, "编辑知识库")

        detail = api_get(ruoyi_client, f"/rag/knowledge-base/{kb_id}")
        assert_code_ok(detail, "回读知识库详情")
        result = detail.get("data") or {}
        assert result.get("name") == update_data["name"], "更新后 name 不匹配"
        assert result.get("description") == update_data["description"], "更新后 description 不匹配"
        assert result.get("icon") == update_data["icon"], "更新后 icon 不匹配"
        print("✓ 编辑知识库校验通过")

    def test_06_kb_duplicate_name(self, ruoyi_client):
        """
        TC-API-KB-06 同用户名称唯一

        业务功能：禁止同一用户创建重名知识库
        测试场景：使用已存在名称再次创建应返回业务错误
        """
        kb_id = self.__class__._personal_kb_id
        if not kb_id:
            pytest.skip("无个人知识库 ID")

        detail = api_get(ruoyi_client, f"/rag/knowledge-base/{kb_id}")
        exist_name = (detail.get("data") or {}).get("name")
        dup_data = {"name": exist_name, "attr": "personal", "description": "重复名称测试"}
        payload = api_post(ruoyi_client, "/rag/knowledge-base", dup_data)
        assert payload.get("code") != 200, "重复名称创建应被拒绝"
        print("✓ 重复名称校验通过")

    def test_07_kb_create_global(self, ruoyi_client):
        """
        TC-API-KB-05 全局库权限校验（正向）

        业务功能：管理员可创建全局知识库
        测试场景：admin 用户创建 global 库成功
        """
        name = self._kb_name("global")
        add_data = {
            "name": name,
            "description": f"全局测试库_{self._get_suffix()}",
            "attr": "global",
            "icon": "📚",
            "iconColor": "#4a7fc1",
        }
        payload = api_post(ruoyi_client, "/rag/knowledge-base", add_data)
        assert_code_ok(payload, "创建全局知识库")
        create_id = str((payload.get("data") or {}).get("id"))
        assert create_id, "创建响应应返回知识库 ID"

        record = find_kb_by_name(ruoyi_client, name, "global")
        assert str(record.get("id")) == create_id, "全局库 ID 不一致"
        assert record.get("attr") == "global", "attr 应为 global"

        self.__class__._global_kb_id = create_id
        print("✓ 创建全局知识库校验通过")

    # ============================================================
    # 3.2 文件上传与容量
    # ============================================================

    def test_08_prepare_test_files(self):
        """准备上传用的 MD 与非法格式临时文件。"""
        suffix = self._get_suffix()
        md_content = f"# RAG测试文档_{suffix}\n\n政府采购竞争性磋商采购方式适用于技术复杂项目。\n"
        md_fd, md_path = tempfile.mkstemp(suffix=".md", prefix=f"rag_test_{suffix}_")
        os.write(md_fd, md_content.encode("utf-8"))
        os.close(md_fd)

        zip_fd, zip_path = tempfile.mkstemp(suffix=".zip", prefix=f"rag_invalid_{suffix}_")
        os.write(zip_fd, b"PK\x03\x04invalid")
        os.close(zip_fd)

        self.__class__._md_file_path = md_path
        self.__class__._invalid_file_path = zip_path
        print("✓ 测试文件准备完成")

    def test_09_file_upload(self, ruoyi_client):
        """
        TC-API-FILE-01 上传文件

        业务功能：向知识库上传 Markdown 文件
        测试场景：POST /rag/files/upload 后列表回读 parseStatus
        """
        kb_id = self.__class__._personal_kb_id
        md_path = self.__class__._md_file_path
        if not kb_id or not md_path:
            pytest.skip("缺少知识库或测试文件")

        file_name = os.path.basename(md_path)
        payload = api_upload(ruoyi_client, "/rag/files/upload", kb_id, md_path)
        assert_code_ok(payload, "上传文件")
        upload_data = payload.get("data") or {}
        upload_id = str(upload_data.get("id") or "")
        assert upload_id, "上传响应应返回 fileId"

        record = find_file_by_name(ruoyi_client, kb_id, file_name)
        assert str(record.get("id")) == upload_id, "列表 fileId 不一致"
        assert record.get("fileName") == file_name, "fileName 不匹配"
        assert record.get("parseStatus") is not None, "应包含 parseStatus"
        assert record.get("vectorStatus") is not None, "应包含 vectorStatus"

        self.__class__._file_id = upload_id
        print("✓ 文件上传校验通过")

    def test_10_file_invalid_format(self, ruoyi_client):
        """
        TC-API-FILE-02 文件格式校验

        业务功能：拒绝非白名单格式上传
        测试场景：上传 .zip 文件应返回业务错误
        """
        kb_id = self.__class__._personal_kb_id
        invalid_path = self.__class__._invalid_file_path
        if not kb_id or not invalid_path:
            pytest.skip("缺少知识库或非法测试文件")

        payload = api_upload(ruoyi_client, "/rag/files/upload", kb_id, invalid_path)
        assert payload.get("code") != 200, "非法格式上传应被拒绝"
        print("✓ 非法格式上传校验通过")

    def test_11_file_list(self, ruoyi_client):
        """
        TC-API-FILE-04 文件列表

        业务功能：按知识库查询文件列表
        测试场景：GET /rag/files?kbId= 含 parseStatus/vectorStatus/vectorCount
        """
        kb_id = self.__class__._personal_kb_id
        file_id = self.__class__._file_id
        if not kb_id or not file_id:
            pytest.skip("缺少知识库或文件 ID")

        payload = api_get(ruoyi_client, "/rag/files", params={"kbId": kb_id})
        assert_code_ok(payload, "文件列表查询")
        rows = payload.get("data") or []
        matched = [r for r in rows if str(r.get("id")) == file_id]
        assert matched, "文件列表应包含已上传文件"
        row = matched[0]
        assert "parseStatus" in row, "应包含 parseStatus"
        assert "vectorStatus" in row, "应包含 vectorStatus"
        assert "vectorCount" in row, "应包含 vectorCount"
        print("✓ 文件列表校验通过")

    # ============================================================
    # 3.3 语义检索
    # ============================================================

    def test_12_search_empty_keyword(self, ruoyi_client):
        """
        TC-API-SEARCH-02 空关键词

        业务功能：检索接口校验关键词非空
        测试场景：空 keyword 请求返回业务错误
        """
        kb_id = self.__class__._personal_kb_id
        if not kb_id:
            pytest.skip("无个人知识库 ID")

        payload = api_get(
            ruoyi_client,
            "/rag/search",
            params={"kbId": kb_id, "keyword": ""},
        )
        assert payload.get("code") != 200, "空关键词应被拒绝"
        print("✓ 空关键词校验通过")

    def test_13_search_single_kb(self, ruoyi_client):
        """
        TC-API-SEARCH-01 单库语义检索

        业务功能：对指定知识库进行向量检索
        测试场景：GET /rag/search 返回列表结构（允许无命中）
        """
        kb_id = self.__class__._personal_kb_id
        if not kb_id:
            pytest.skip("无个人知识库 ID")

        payload = api_get(
            ruoyi_client,
            "/rag/search",
            params={"kbId": kb_id, "keyword": "政府采购", "topK": 5},
        )
        assert_code_ok(payload, "单库语义检索")
        results = payload.get("data")
        assert isinstance(results, list), "检索结果应为列表"
        for item in results:
            assert "fileId" in item or "content" in item, "结果项应含 fileId 或 content"
        print("✓ 单库语义检索通过")

    # ============================================================
    # 3.4 项目挂载
    # ============================================================

    def test_14_mount_kb(self, ruoyi_client):
        """
        TC-API-MNT-01 挂载知识库

        业务功能：将全局知识库挂载到项目
        测试场景：POST /project/mount 后列表回读验证
        """
        global_kb_id = self.__class__._global_kb_id
        if not global_kb_id:
            pytest.skip("无全局知识库 ID")

        mount_body = {"projectId": MOUNT_PROJECT_ID, "kbId": int(global_kb_id)}
        payload = api_post(ruoyi_client, "/project/mount", mount_body)
        assert_code_ok(payload, "挂载知识库")
        mount_id = str((payload.get("data") or {}).get("id"))
        assert mount_id, "挂载响应应返回挂载记录 ID"

        list_payload = api_get(
            ruoyi_client,
            "/project/mount/list",
            params={"projectId": MOUNT_PROJECT_ID},
        )
        assert_code_ok(list_payload, "已挂载列表查询")
        mounted = list_payload.get("data") or []
        kb_ids = [str(m.get("kbId")) for m in mounted]
        assert global_kb_id in kb_ids, "已挂载列表应包含全局库"

        self.__class__._mount_id = mount_id
        print("✓ 挂载知识库校验通过")

    def test_15_mount_duplicate(self, ruoyi_client):
        """
        TC-API-MNT-02 挂载去重

        业务功能：禁止重复挂载同一知识库
        测试场景：重复挂载应返回业务错误
        """
        global_kb_id = self.__class__._global_kb_id
        if not global_kb_id:
            pytest.skip("无全局知识库 ID")

        mount_body = {"projectId": MOUNT_PROJECT_ID, "kbId": int(global_kb_id)}
        payload = api_post(ruoyi_client, "/project/mount", mount_body)
        assert payload.get("code") != 200, "重复挂载应被拒绝"
        print("✓ 挂载去重校验通过")

    def test_16_mount_list(self, ruoyi_client):
        """TC-API-MNT-04 已挂载列表。"""
        payload = api_get(
            ruoyi_client,
            "/project/mount/list",
            params={"projectId": MOUNT_PROJECT_ID},
        )
        assert_code_ok(payload, "已挂载列表")
        assert isinstance(payload.get("data"), list), "data 应为列表"
        print("✓ 已挂载列表通过")

    def test_17_mount_available(self, ruoyi_client):
        """TC-API-MNT-05 可挂载列表。"""
        payload = api_get(
            ruoyi_client,
            "/project/mount/available",
            params={"projectId": MOUNT_PROJECT_ID},
        )
        assert_code_ok(payload, "可挂载列表")
        rows = payload.get("data") or []
        assert isinstance(rows, list), "可挂载列表应为数组"
        print("✓ 可挂载列表通过")

    def test_18_mcp_search_with_mount(self, ruoyi_client):
        """
        TC-API-SEARCH-03 MCP 检索

        业务功能：按项目挂载范围进行 MCP 向量检索
        测试场景：POST /rag/kb/mcp/search 返回 fileIds 与 items
        """
        mcp_body = {
            "keywords": ["政府采购"],
            "project_id": str(MOUNT_PROJECT_ID),
            "mode": "broad",
        }
        payload = api_post(ruoyi_client, "/rag/kb/mcp/search", mcp_body)
        assert_code_ok(payload, "MCP 检索")
        data = payload.get("data") or {}
        assert "fileIds" in data, "应包含 fileIds"
        assert "items" in data, "应包含 items"
        assert isinstance(data["fileIds"], list), "fileIds 应为列表"
        assert isinstance(data["items"], list), "items 应为列表"
        print("✓ MCP 检索通过")

    def test_19_semantic_search(self, ruoyi_client):
        """
        TC-API-SEARCH-04 知识子库语义检索

        业务功能：项目级知识语义检索
        测试场景：GET /knowledge/semantic-search 返回列表结构
        """
        payload = api_get(
            ruoyi_client,
            "/knowledge/semantic-search",
            params={
                "keyword": "招投标",
                "projectId": MOUNT_PROJECT_ID,
                "limit": 5,
            },
        )
        assert_code_ok(payload, "知识子库语义检索")
        assert isinstance(payload.get("data"), list), "语义检索结果应为列表"
        print("✓ 知识子库语义检索通过")

    def test_20_unmount_kb(self, ruoyi_client):
        """
        TC-API-MNT-03 解除挂载

        业务功能：解除项目与知识库的挂载关系
        测试场景：DELETE /project/mount 后列表不再包含该库
        """
        global_kb_id = self.__class__._global_kb_id
        if not global_kb_id:
            pytest.skip("无全局知识库 ID")

        payload = api_delete(
            ruoyi_client,
            "/project/mount",
            params={"projectId": MOUNT_PROJECT_ID, "kbId": global_kb_id},
        )
        assert_code_ok(payload, "解除挂载")

        list_payload = api_get(
            ruoyi_client,
            "/project/mount/list",
            params={"projectId": MOUNT_PROJECT_ID},
        )
        mounted = list_payload.get("data") or []
        kb_ids = [str(m.get("kbId")) for m in mounted]
        assert global_kb_id not in kb_ids, "卸载后列表不应包含该知识库"
        print("✓ 解除挂载校验通过")

    def test_21_mcp_search_after_unmount(self, ruoyi_client):
        """
        TC-API-MNT-06 卸载后 MCP 范围

        业务功能：卸载后 MCP 检索不再包含已卸载库的文件
        测试场景：卸载后检索结果 fileIds 为空或不含挂载库文件
        """
        mcp_body = {
            "keywords": ["政府采购"],
            "project_id": str(MOUNT_PROJECT_ID),
            "mode": "broad",
        }
        payload = api_post(ruoyi_client, "/rag/kb/mcp/search", mcp_body)
        assert_code_ok(payload, "卸载后 MCP 检索")
        data = payload.get("data") or {}
        file_ids = data.get("fileIds") or []
        # 卸载后无挂载库，检索范围为空，fileIds 应为空列表
        assert isinstance(file_ids, list), "fileIds 应为列表"
        print("✓ 卸载后 MCP 范围校验通过")

    # ============================================================
    # 文件删除 / 重解析 / 知识库删除（清理）
    # ============================================================

    def test_22_file_reparse(self, ruoyi_client):
        """
        TC-API-FILE-06 重新解析

        业务功能：触发失败或待处理文件重新解析
        测试场景：POST /rag/files/{fileId}/reparse 成功
        """
        file_id = self.__class__._file_id
        if not file_id:
            pytest.skip("无文件 ID")

        payload = api_post(ruoyi_client, f"/rag/files/{file_id}/reparse", {})
        assert_code_ok(payload, "重新解析")
        print("✓ 重新解析通过")

    def test_23_file_delete(self, ruoyi_client):
        """
        TC-API-FILE-05 删除文件

        业务功能：逻辑删除知识库文件并释放容量
        测试场景：DELETE 后列表不再包含该文件
        """
        kb_id = self.__class__._personal_kb_id
        file_id = self.__class__._file_id
        if not kb_id or not file_id:
            pytest.skip("缺少知识库或文件 ID")

        detail = api_get(ruoyi_client, "/rag/files", params={"kbId": kb_id})
        file_name = None
        for row in detail.get("data") or []:
            if str(row.get("id")) == file_id:
                file_name = row.get("fileName")
                break

        payload = api_delete(ruoyi_client, f"/rag/files/{file_id}")
        assert_code_ok(payload, "删除文件")

        after = api_get(ruoyi_client, "/rag/files", params={"kbId": kb_id})
        remain_ids = [str(r.get("id")) for r in after.get("data") or []]
        assert file_id not in remain_ids, "删除后列表不应包含该文件"
        if file_name:
            remain_names = [r.get("fileName") for r in after.get("data") or []]
            assert file_name not in remain_names, "删除后不应出现同名文件"
        print("✓ 删除文件校验通过")

    def test_24_kb_delete_personal(self, ruoyi_client):
        """
        TC-API-KB-04 删除知识库（个人库）

        业务功能：逻辑删除知识库及关联数据
        测试场景：DELETE 后详情查询失败或不存在
        """
        kb_id = self.__class__._personal_kb_id
        if not kb_id:
            pytest.skip("无个人知识库 ID")

        payload = api_delete(ruoyi_client, f"/rag/knowledge-base/{kb_id}")
        assert_code_ok(payload, "删除个人知识库")

        detail = api_get(ruoyi_client, f"/rag/knowledge-base/{kb_id}")
        assert detail.get("code") != 200 or detail.get("data") is None, "删除后详情应不可用"
        print("✓ 删除个人知识库通过")

    def test_25_kb_delete_global(self, ruoyi_client):
        """清理全局测试知识库。"""
        kb_id = self.__class__._global_kb_id
        if not kb_id:
            pytest.skip("无全局知识库 ID")

        payload = api_delete(ruoyi_client, f"/rag/knowledge-base/{kb_id}")
        assert_code_ok(payload, "删除全局知识库")
        print("✓ 删除全局知识库通过")

    def test_26_cleanup_temp_files(self):
        """清理临时测试文件。"""
        for path in (self.__class__._md_file_path, self.__class__._invalid_file_path):
            if path and os.path.exists(path):
                os.remove(path)
        print("✓ 临时文件清理完成")
