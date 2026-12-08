import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { AuthInterceptor } from './core/interceptors/auth.interceptor';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { CustomerComponent } from './components/admin/customer/customer.component';
import { CardComponent } from './components/admin/card/card.component';
import { DepositComponent } from './components/admin/deposit/deposit.component';
import { SettingComponent } from './components/admin/setting/setting.component';
import { RegulationComponent } from './components/admin/regulation/regulation.component';
import { ContactsComponent } from './components/admin/contacts/contacts.component';
import { MessageComponent } from './components/admin/message/message.component';
import { UserComponent } from './components/admin/user/user.component';
import { UserProfileComponent } from './components/admin/user-profile/user-profile.component';
import { AdminHeaderComponent } from './layouts/admin-layout/admin-header/admin-header.component';
import { AdminFooterComponent } from './layouts/admin-layout/admin-footer/admin-footer.component';
import { CustomerHeaderComponent } from './layouts/customer-layout/customer-header/customer-header.component';
import { CustomerFooterComponent } from './layouts/customer-layout/customer-footer/customer-footer.component';
import { AdminLayoutComponent } from './layouts/admin-layout/admin-layout.component';
import { CustomerLayoutComponent } from './layouts/customer-layout/customer-layout.component';
import { HomeComponent } from './components/customer/home/home.component';
import { LoginComponent } from './connexion/admin/login/login.component';
import { ForgotPasswordComponent } from './connexion/admin/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './connexion/admin/reset-password/reset-password.component';
import { LogoutComponent } from './connexion/admin/logout/logout.component';
import { AuthenticationLayoutComponent } from './layouts/authentication-layout/authentication-layout.component';
import { DashboardComponent } from './components/admin/dashboard/dashboard.component';
import { StatistiqueComponent } from './components/admin/statistique/statistique.component';
import { AdminMenuComponent } from './layouts/admin-layout/admin-menu/admin-menu.component';
import { RegisterComponent } from './connexion/admin/register/register.component';
import { CashboxComponent } from './components/admin/cashbox/cashbox.component';
import { CustomerLogoutComponent } from './connexion/customer/customer-logout/customer-logout.component';
import { DashboardCustomerComponent } from './components/customer/dashboard-customer/dashboard-customer.component';
import { ProfileCustomerComponent } from './components/customer/profile-customer/profile-customer.component';
import { ChatCustomerComponent } from './components/customer/chat-customer/chat-customer.component';
import { ChatComponent } from './components/admin/chat/chat.component';
import { AgencyScheduleComponent } from './components/admin/agency-schedule/agency-schedule.component';
import { SalaryPaymentComponent } from './components/admin/salary-payment/salary-payment.component';
import { ReportComponent } from './components/admin/report/report.component';
import { MyReportComponent } from './components/admin/my-report/my-report.component';
import { ContractComponent } from './components/admin/contract/contract.component';
import { UnpaidMonthComponent } from './components/admin/unpaid-month/unpaid-month.component';
import { LoanRequestComponent } from './components/admin/loan-request/loan-request.component';
import { LoanCustomerComponent } from './components/customer/loan-customer/loan-customer.component';
import { LoanPaymentComponent } from './components/admin/loan-payment/loan-payment.component';
import { MySalaryPaymentComponent } from './components/admin/my-salary-payment/my-salary-payment.component';
import { MyContractComponent } from './components/admin/my-contract/my-contract.component';

@NgModule({
  declarations: [
    AppComponent,
    CustomerComponent,
    CardComponent,
    DepositComponent,
    SettingComponent,
    RegulationComponent,
    ContactsComponent,
    MessageComponent,
    UserComponent,
    UserProfileComponent,
    AdminHeaderComponent,
    AdminFooterComponent,
    CustomerHeaderComponent,
    CustomerFooterComponent,
    AdminLayoutComponent,
    CustomerLayoutComponent,
    HomeComponent,
    LoginComponent,
    ForgotPasswordComponent,
    ResetPasswordComponent,
    LogoutComponent,
    AuthenticationLayoutComponent,
    DashboardComponent,
    StatistiqueComponent,
    AdminMenuComponent,
    RegisterComponent,
    CashboxComponent,
    CustomerLogoutComponent,
    DashboardCustomerComponent,
    ProfileCustomerComponent,
    ChatCustomerComponent,
    ChatComponent,
    AgencyScheduleComponent,
    SalaryPaymentComponent,
    ReportComponent,
    MyReportComponent,
    ContractComponent,
    UnpaidMonthComponent,
    LoanRequestComponent,
    LoanCustomerComponent,
    LoanPaymentComponent,
    MySalaryPaymentComponent,
    MyContractComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    RouterModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule,
    CommonModule

  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
