/**
 * 企业信息模块 API 接口层
 * 当前使用mock数据，后端接口开发完成后替换为真实request调用
 */
import request from '@/utils/request'

// ===== 企业基本信息 =====

/** 查询企业基本信息 */
export function getEnterpriseInfo() {
  return request({
    url: '/system/enterprise/info',
    method: 'get'
  })
}

/** 修改企业基本信息 */
export function updateEnterpriseInfo(data) {
  return request({
    url: '/system/enterprise/info',
    method: 'put',
    data: data
  })
}

/** 上传企业Logo */
export function uploadEnterpriseLogo(data) {
  return request({
    url: '/system/enterprise/logo',
    method: 'post',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data: data
  })
}

// ===== 项目人员信息库 =====

/** 查询人员档案列表 */
export function listPersonnel(query) {
  return request({
    url: '/system/enterprise/personnel/list',
    method: 'get',
    params: query
  })
}

/** 查询人员档案详情 */
export function getPersonnel(id) {
  return request({
    url: '/system/enterprise/personnel/' + id,
    method: 'get'
  })
}

/** 新增人员档案 */
export function addPersonnel(data) {
  return request({
    url: '/system/enterprise/personnel',
    method: 'post',
    data: data
  })
}

/** 修改人员档案 */
export function updatePersonnel(data) {
  return request({
    url: '/system/enterprise/personnel',
    method: 'put',
    data: data
  })
}

/** 删除人员档案 */
export function delPersonnel(id) {
  return request({
    url: '/system/enterprise/personnel/' + id,
    method: 'delete'
  })
}

// ===== 企业证书管理 =====

/** 查询证书列表 */
export function listCertificate(query) {
  return request({
    url: '/system/enterprise/certificate/list',
    method: 'get',
    params: query
  })
}

/** 查询证书详情 */
export function getCertificate(id) {
  return request({
    url: '/system/enterprise/certificate/' + id,
    method: 'get'
  })
}

/** 新增证书 */
export function addCertificate(data) {
  return request({
    url: '/system/enterprise/certificate',
    method: 'post',
    data: data
  })
}

/** 修改证书 */
export function updateCertificate(data) {
  return request({
    url: '/system/enterprise/certificate',
    method: 'put',
    data: data
  })
}

/** 删除证书 */
export function delCertificate(id) {
  return request({
    url: '/system/enterprise/certificate/' + id,
    method: 'delete'
  })
}

// ===== 企业业绩档案 =====

/** 查询业绩列表 */
export function listPerformance(query) {
  return request({
    url: '/system/enterprise/performance/list',
    method: 'get',
    params: query
  })
}

/** 查询业绩详情 */
export function getPerformance(id) {
  return request({
    url: '/system/enterprise/performance/' + id,
    method: 'get'
  })
}

/** 新增业绩 */
export function addPerformance(data) {
  return request({
    url: '/system/enterprise/performance',
    method: 'post',
    data: data
  })
}

/** 修改业绩 */
export function updatePerformance(data) {
  return request({
    url: '/system/enterprise/performance',
    method: 'put',
    data: data
  })
}

/** 删除业绩 */
export function delPerformance(id) {
  return request({
    url: '/system/enterprise/performance/' + id,
    method: 'delete'
  })
}

// ===== 财务信息维护 =====

/** 查询财务信息 */
export function getFinanceInfo() {
  return request({
    url: '/system/enterprise/finance/info',
    method: 'get'
  })
}

/** 修改财务信息 */
export function updateFinanceInfo(data) {
  return request({
    url: '/system/enterprise/finance/info',
    method: 'put',
    data: data
  })
}

/** 上传财务文件 */
export function uploadFinanceFile(data) {
  return request({
    url: '/system/enterprise/finance/file',
    method: 'post',
    data: data
  })
}

/** 删除财务文件 */
export function delFinanceFile(id) {
  return request({
    url: '/system/enterprise/finance/file/' + id,
    method: 'delete'
  })
}
