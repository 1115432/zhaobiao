import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-project-change',
  template: `
    <div class="mat-layout-shadow" style="padding: 0 20px 0 20px;">
      <app-page-title title="项目变更"></app-page-title>
      <div style="padding: 20px;">
        <p>项目变更页面内容</p>
      </div>
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectChangeComponent implements OnInit {

  constructor() { }

  ngOnInit(): void {
  }

}
