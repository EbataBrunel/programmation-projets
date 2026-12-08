import { Component } from '@angular/core';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
  selector: 'app-admin-layout',
  templateUrl: './admin-layout.component.html',
  styleUrls: ['./admin-layout.component.css']
})
export class AdminLayoutComponent {

  bgTheme: any;

  setting$ = this.settingService.setting$;

  constructor(
      private settingService: SettingService
  ){}

  ngOnInit() {

    this.setting$.subscribe(setting => { this.bgTheme = setting?.theme; });
  }

}
