import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CustomerLayoutComponent } from './layouts/customer-layout/customer-layout.component';
import { AdminLayoutComponent } from './layouts/admin-layout/admin-layout.component';
import { AuthenticationLayoutComponent } from './layouts/authentication-layout/authentication-layout.component';
import { HomeComponent } from './components/customer/home/home.component';
import { CustomerComponent } from './components/admin/customer/customer.component';

import { DashboardComponent } from './components/admin/dashboard/dashboard.component';
import { AuthGuardService } from './services/authentication/auth-guard.service';
import { UserComponent } from './components/admin/user/user.component';
import { UserProfileComponent } from './components/admin/user-profile/user-profile.component';
import { MessageComponent } from './components/admin/message/message.component';
import { ContactsComponent } from './components/admin/contacts/contacts.component';
import { RegulationComponent } from './components/admin/regulation/regulation.component';
import { SettingComponent } from './components/admin/setting/setting.component';
import { StatistiqueComponent } from './components/admin/statistique/statistique.component';

import { LoginComponent } from './connexion/admin/login/login.component';
import { LogoutComponent } from './connexion/admin/logout/logout.component';
import { ForgotPasswordComponent } from './connexion/admin/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './connexion/admin/reset-password/reset-password.component';
import { RegisterComponent } from './connexion/admin/register/register.component';
import { CardComponent } from './components/admin/card/card.component';
import { DepositComponent } from './components/admin/deposit/deposit.component';
import { CashboxComponent } from './components/admin/cashbox/cashbox.component';
import { DashboardCustomerComponent } from './components/customer/dashboard-customer/dashboard-customer.component';
import { CustomerLogoutComponent } from './connexion/customer/customer-logout/customer-logout.component';
import { ProfileCustomerComponent } from './components/customer/profile-customer/profile-customer.component';
import { ChatCustomerComponent } from './components/customer/chat-customer/chat-customer.component';
import { ChatComponent } from './components/admin/chat/chat.component';
import { AgencyScheduleComponent } from './components/admin/agency-schedule/agency-schedule.component';
import { SalaryPaymentComponent } from './components/admin/salary-payment/salary-payment.component';
import { ReportComponent } from './components/admin/report/report.component';
import { MyReportComponent } from './components/admin/my-report/my-report.component';
import { ContractComponent } from './components/admin/contract/contract.component';
import { UnpaidMonthComponent } from './components/admin/unpaid-month/unpaid-month.component';
import { LoanCustomerComponent } from './components/customer/loan-customer/loan-customer.component';
import { LoanRequestComponent } from './components/admin/loan-request/loan-request.component';
import { LoanPaymentComponent } from './components/admin/loan-payment/loan-payment.component';
import { MySalaryPaymentComponent } from './components/admin/my-salary-payment/my-salary-payment.component';
import { MyContractComponent } from './components/admin/my-contract/my-contract.component';
import { CustomerGuardService } from './services/authentication/customer-guard.service';
import { RoleGuardService } from './services/authentication/role-guard.service';


const routes: Routes = [
  { path: "", pathMatch: "full", redirectTo: "home" },

  {
    path: '',
    component: AdminLayoutComponent,
    children: [

      { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuardService] },
      { path: 'users', component: UserComponent, canActivate: [AuthGuardService]},
      { path: 'customers', component: CustomerComponent, canActivate: [AuthGuardService] },
      { path: 'user-profile', component: UserProfileComponent, canActivate: [AuthGuardService] },
      { path: 'cards', component: CardComponent, canActivate: [AuthGuardService] },
      { path: 'deposits', component: DepositComponent, canActivate: [AuthGuardService] },
      { path: 'cash-boxes', component: CashboxComponent, canActivate: [AuthGuardService] },
      { path: 'messages', component: MessageComponent, canActivate: [AuthGuardService] },
      { path: 'regulations', component: RegulationComponent, canActivate: [AuthGuardService] },
      { path: 'contacts', component: ContactsComponent, canActivate: [AuthGuardService] },
      { path: 'chats', component: ChatComponent, canActivate: [AuthGuardService] },
      { path: 'agency-schedules', component: AgencyScheduleComponent, canActivate: [AuthGuardService] },
      { path: 'contracts', component: ContractComponent, canActivate: [AuthGuardService] },
      { path: 'my-contracts', component: MyContractComponent, canActivate: [AuthGuardService] },
      { path: 'payments', component: SalaryPaymentComponent, canActivate: [AuthGuardService] },
      { path: 'my-payments', component: MySalaryPaymentComponent, canActivate: [AuthGuardService] },
      { path: 'unpaid-months', component: UnpaidMonthComponent, canActivate: [AuthGuardService] },
      { path: 'my-reports', component: MyReportComponent, canActivate: [AuthGuardService] },
      { path: 'loan-requests', component: LoanRequestComponent, canActivate: [AuthGuardService] },
      { path: 'loan-payments', component: LoanPaymentComponent, canActivate: [AuthGuardService] },
      { path: 'reports', component: ReportComponent, canActivate: [AuthGuardService] },
      { path: 'settings', component: SettingComponent, canActivate: [AuthGuardService] },
      { path: 'statistiques', component: StatistiqueComponent, canActivate: [AuthGuardService]},

      {
        path: 'settings',
        component: SettingComponent,
        canActivate: [RoleGuardService],
        data: {
          roles: ['ROLE_SUPADMIN']
        }
      }

    ]
  },

  {
    path: '',
    component: CustomerLayoutComponent,
    children: [

      { path: 'home', component: HomeComponent},
      { path: 'db-customer', component: DashboardCustomerComponent, canActivate: [CustomerGuardService]},
      { path: 'profile-customer', component: ProfileCustomerComponent, canActivate: [CustomerGuardService]},
      { path: 'chat-customer', component: ChatCustomerComponent, canActivate: [CustomerGuardService]},
      { path: 'laon-customer', component: LoanCustomerComponent, canActivate: [CustomerGuardService]},
      { path: 'logout-customer', component: CustomerLogoutComponent },
    ]
  },

  {
      path: '',
      component: AuthenticationLayoutComponent,
      children: [
        { path: "register", component: RegisterComponent },
        { path: "login", component: LoginComponent },
        { path: "logout", component: LogoutComponent },
        { path: 'forgot-password', component: ForgotPasswordComponent },
        { path: 'reset-password', component: ResetPasswordComponent }
      ]
  },

  { path: '**', redirectTo: 'home' }, // si URL inconnue, on renvoie login

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
