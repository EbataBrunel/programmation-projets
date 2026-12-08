import { Component } from '@angular/core';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
  selector: 'app-customer-layout',
  templateUrl: './customer-layout.component.html',
  styleUrls: ['./customer-layout.component.css']
})
export class CustomerLayoutComponent {

  bgTheme: any;

  setting$ = this.settingService.setting$;

  constructor(
      private settingService: SettingService
  ){}

   ngOnInit() {

      this.setting$.subscribe(setting => { this.bgTheme = setting?.theme; });
  }
}
