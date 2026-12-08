
import { Injectable } from '@angular/core';
import {
  CanActivate,
  ActivatedRouteSnapshot,
  Router,
  UrlTree
} from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class RoleGuardService implements CanActivate {

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  canActivate(
    route: ActivatedRouteSnapshot
  ): boolean | UrlTree {

    if (!this.authService.isAuthenticated()) {
      return this.router.createUrlTree(['/login']);
    }

    const allowedRoles =
      route.data['roles'] as string[] | undefined;

    if (
      !allowedRoles ||
      allowedRoles.some(role =>
        this.authService.getRoles().includes(role)
      )
    ) {
      return true;
    }

    return this.router.createUrlTree(['/home']);
  }
}
