import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { SettingService } from 'src/app/services/setting/setting.service';

@Component({
  selector: 'app-admin-menu',
  templateUrl: './admin-menu.component.html',
  styleUrls: ['./admin-menu.component.css']
})
export class AdminMenuComponent {

  bodyTheme: any;

  usersOpen = false;
  messagesOpen = false;
  reportsOpen = false;
  salariesOpen = false;
  loansOpen = false;

  isAdmin$ = this.authService.isAdmin$;
  isSupAdmin$ = this.authService.isSupAdmin$
  customerUser$ = this.authService.currentUser$;
  setting$ = this.settingService.setting$;

  constructor(
    private router: Router,
    private authService: AuthService,
    private settingService: SettingService) {}

  // ==========================================
  // FERMER TOUS LES MENUS
  // ==========================================

  closeAllMenus(): void {
    this.usersOpen = false;
    this.messagesOpen = false;
    this.reportsOpen = false;
    this.salariesOpen = false;
    this.loansOpen = false;
  }


  // ==========================================
  // UTILISATEURS
  // ==========================================

  toggleUsers(): void {
    const shouldOpen = !this.usersOpen;

    this.closeAllMenus();

    this.usersOpen = shouldOpen;
  }

  keepUsersOpen(): void {
    this.closeAllMenus();
    this.usersOpen = true;
  }

  isUsersMenuActive(): boolean {
    return this.router.url.startsWith('/users')
        || this.router.url.startsWith('/customers');
  }


  // ==========================================
  // DISCUSSION
  // ==========================================

  toggleMessages(): void {
    const shouldOpen = !this.messagesOpen;

    this.closeAllMenus();

    this.messagesOpen = shouldOpen;
  }

  keepMessagesOpen(): void {
    this.closeAllMenus();
    this.messagesOpen = true;
  }

  isMessagesMenuActive(): boolean {
    return this.router.url.startsWith('/messages')
        || this.router.url.startsWith('/chats')
        || this.router.url.startsWith('/contacts');
  }


  // ==========================================
  // RAPPORTS
  // ==========================================

  toggleReports(): void {
    const shouldOpen = !this.reportsOpen;

    this.closeAllMenus();

    this.reportsOpen = shouldOpen;
  }

  keepReportsOpen(): void {
    this.closeAllMenus();
    this.reportsOpen = true;
  }

  isReportsMenuActive(): boolean {
    return this.router.url.startsWith('/my-reports')
        || this.router.url.startsWith('/reports');
  }

  // ==========================================
  // SALAIRE
  // ==========================================

  toggleSalaries(): void {
    const shouldOpen = !this.salariesOpen;

    this.closeAllMenus();

    this.salariesOpen = shouldOpen;
  }

  keepSalariesOpen(): void {
    this.closeAllMenus();
    this.salariesOpen = true;
  }

  isSalariesMenuActive(): boolean {
    return this.router.url.startsWith('/contracts')
        || this.router.url.startsWith('/my-contracts')
        || this.router.url.startsWith('/payments')
        || this.router.url.startsWith('/my-payments')
        || this.router.url.startsWith('/unpaid-months');
  }


  // ==========================================
  // PRET
  // ==========================================

  toggleLoans(): void {
    const shouldOpen = !this.loansOpen;

    this.closeAllMenus();

    this.loansOpen = shouldOpen;
  }

  keepLoansOpen(): void {
    this.closeAllMenus();
    this.loansOpen = true;
  }

  isLoansMenuActive(): boolean {
    return this.router.url.startsWith('/loan-requests')
        || this.router.url.startsWith('/loan-payments')
  }
}
