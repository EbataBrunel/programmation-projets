import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CustomerService } from 'src/app/services/customer/customer.service';

@Component({
  selector: 'app-customer-logout',
  templateUrl: './customer-logout.component.html'
})
export class CustomerLogoutComponent {
   constructor(private customerService: CustomerService, private router: Router){}
    ngOnInit() {
      this.customerService.customerLogout();
      this.router.navigate(['/home']);
    }
}
