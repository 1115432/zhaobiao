import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';

@Component({
  selector: 'apqp-sider',
  templateUrl: './sider.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ApqpSiderComponent implements OnInit {

  isCollapsed = false;

  menuList = [
    { title: '项目管理', link: 'project-list', icon: '', show: true, acl: [] },
    { title: '项目变更', link: 'project-change', icon: '', show: true, acl: [] },
    { title: '客户管理', link: 'customer-management', icon: '', show: true, acl: [] },
    { title: '有害物质管理', link: 'hazardous-material', icon: '', show: true, acl: [] },
    { title: '产品分类管理', link: 'product-category', icon: '', show: true, acl: [] },
    { title: '项目分类与流程配置', link: 'project-category-flow', icon: '', show: true, acl: [] },
    { title: '表单模板库', link: 'form-template', icon: '', show: true, acl: [] }
  ];

  constructor() { }

  ngOnInit(): void {
  }

  toggleCollapse(): void {
    this.isCollapsed = !this.isCollapsed;
  }

  trackByFn(index: number, item: any): any {
    return item.link;
  }
}
