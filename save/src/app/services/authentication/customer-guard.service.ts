
import { Injectable } from '@angular/core';
import {
  CanActivate,
  Router,
  UrlTree
} from '@angular/router';
import { CustomerService } from '../customer/customer.service';

@Injectable({
  providedIn: 'root'
})
export class CustomerGuardService implements CanActivate {

  constructor(
    private customerService: CustomerService,
    private router: Router
  ) {}

  canActivate(): boolean | UrlTree {
    if (this.customerService.isCustomerAuthenticated()) {
      return true;
    }

    return this.router.createUrlTree(['/home']);
  }
}
