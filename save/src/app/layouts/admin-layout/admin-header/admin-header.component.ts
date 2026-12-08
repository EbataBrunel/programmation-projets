import { Component } from '@angular/core';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { UserProfileService } from 'src/app/services/user-profile/user-profile.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { UserProfile } from 'src/app/core/models/UserProfile';
import { AuthResponse } from 'src/app/core/models/AuthResponse';


@Component({
  selector: 'app-admin-header',
  templateUrl: './admin-header.component.html',
  styleUrls: ['./admin-header.component.css']
})
export class AdminHeaderComponent {

    user: AuthResponse | null = null;
    profile: UserProfile | null = null;;

    countProfiles = 0;
    countNewsRegistrations = 0;

    bgMenu: any;

    error: string = '';

    setting$ = this.settingService.setting$;
    isAdmin$ = this.authService.isAdmin$;
    isSupAdmin$ = this.authService.isSupAdmin$;

    constructor(
      private auth: AuthService,
      private settingService: SettingService,
      private profileService: UserProfileService,
      private authService: AuthService

    ){}

    ngOnInit() {

      this.setting$.subscribe(setting => { this.bgMenu = setting?.headTheme; });

      // 1. Charger l'utilisateur connecté
      this.auth.getCurrentUser().subscribe({
        next: (data) => {
          this.user = data!;
          this.profileService.getProfileByUser(data.publicId).subscribe(
            (profile) => {
              this.profileService.setProfile(profile);
            }
          );
        },
        error: (err) => console.error(err)
      });

      this.profileService.profile$.subscribe({
        next: (profile) => {

          if (profile) {
            this.profile = profile;
          }

        },
        error: (err) => console.error(err)
      });
      this.getCountTodayRegistrations();
      this.loadProfiles();
    }

    getCountTodayRegistrations(){
      this.profileService.getTodayRegistrations().subscribe({
        next: (data) => {
          this.countNewsRegistrations = data.length;
        },
        error: (err) => console.log(err)
      });
    }

    loadProfiles(){
      this.profileService.getProfilesByReasonRemovalNot().subscribe({
        next: (data) => {
          this.countProfiles = data.length;
        },
        error: (error) => {
          console.error('Erreur lors de la récupération des profils', error);
        }
      });
    }

    toggleSidebar(): void {
    document.body.classList.toggle('sb-sidenav-toggled');
  }
}
