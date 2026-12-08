import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/services/authentication/auth.service';

@Component({
  selector: 'app-logout',
  templateUrl: './logout.component.html'
})
export class LogoutComponent {
  constructor(private auth: AuthService, private router: Router){}
  ngOnInit() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
