import { Component } from '@angular/core';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
  selector: 'app-admin-footer',
  templateUrl: './admin-footer.component.html'
})
export class AdminFooterComponent {
  setting$ = this.settingService.setting$;

  constructor(
      private settingService: SettingService
  ){}
}
