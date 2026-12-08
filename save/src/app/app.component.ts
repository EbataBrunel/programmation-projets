import { Component } from '@angular/core';
import { SettingService } from './services/setting/setting.service';
import { FaviconService } from './services/favicon/favicon.service';
import { AuthService } from './services/authentication/auth.service';
import { environment } from './environments/environment';
import { CustomerService } from './services/customer/customer.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {
  title = 'save';

  private rootUrl = `${environment.rootUrl}/uploads`;

  constructor(
    private settingService: SettingService,
    private faviconService: FaviconService,
    private authService: AuthService,
    private customerService: CustomerService
  ) {
    this.settingService.setting$.subscribe(setting => {

      if (setting?.logo) {
        const logoUrl = `${this.rootUrl}/${setting.logo}`;

        this.faviconService.setFavicon(logoUrl);
      }

    });
  }

  ngOnInit(): void {
    this.settingService.loadSetting().subscribe({
      error: err => console.error('Erreur lors du chargement du paramètre', err)
    });
    /** Restaurer l'utilisateur au démarrage */
    if (this.authService.isAuthenticated()) {

      this.authService.restoreCurrentUser();

    }

    if (this.customerService.isCustomerAuthenticated()) {
      this.customerService.restoreCurrentCustomer();
    }
  }
}
