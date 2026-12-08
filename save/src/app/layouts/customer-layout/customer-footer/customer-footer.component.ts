import { Component } from '@angular/core';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
  selector: 'app-customer-footer',
  templateUrl: './customer-footer.component.html'
})
export class CustomerFooterComponent {
    bgFoot: any;

    setting$ = this.settingService.setting$;

    constructor(
      private settingService: SettingService
    ){}

    ngOnInit(): void {
      this.setting$.subscribe(setting => { this.bgFoot = setting?.footTheme; });
    }
}
