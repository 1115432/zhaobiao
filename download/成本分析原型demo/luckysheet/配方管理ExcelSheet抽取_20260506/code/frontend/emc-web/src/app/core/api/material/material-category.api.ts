import { Injectable } from '@angular/core';
import { _HttpClient } from '@core/theme';
import { DefaultResponse } from '@shared/types';
import { MaterialCategoryBo, MaterialCategoryQuery } from '@core/api';

@Injectable()
export class MaterialCategoryApi {

  constructor(private http: _HttpClient) { }

  /**
   * 分页查询原料分类
   */
  listCategory(query: MaterialCategoryQuery) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/list-category`, query);
  }

  /**
   * 获取原料分类详情
   */
  getCategory(id: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/material-category/get-category/${id}`);
  }

  /**
   * 创建原料分类
   */
  createCategory(category: MaterialCategoryBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/create-category`, category);
  }

  /**
   * 更新原料分类
   */
  updateCategory(category: MaterialCategoryBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/update-category`, category);
  }

  /**
   * 删除原料分类
   */
  deleteCategory(ids: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/delete-category`, ids);
  }
}
