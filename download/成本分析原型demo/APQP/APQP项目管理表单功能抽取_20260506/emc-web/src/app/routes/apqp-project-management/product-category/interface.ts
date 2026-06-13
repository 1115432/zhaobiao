export interface ProductCategoryItem {
  id: string;
  categoryName: string;
  projectCategoryIds: string[];
  projectCategoryNames: string[];
  canDelete?: boolean;
}

export interface ProductCategoryListQuery {
  pageParam: {
    pageNum: number;
    pageSize: number;
  };
  categoryName?: string;
}

export interface ProductCategoryListResult {
  list: ProductCategoryItem[];
  total: number;
}

export interface ProductCategoryCreatePayload {
  categoryName: string;
  projectCategoryIds: string[];
}

export interface ProductCategoryUpdatePayload {
  id: string;
  categoryName: string;
  projectCategoryIds: string[];
}

export interface ProjectCategoryOption {
  id: string;
  categoryName: string;
}
