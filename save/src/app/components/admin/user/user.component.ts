import { Component } from '@angular/core';
import { Modal } from 'bootstrap';
import { Title } from '@angular/platform-browser';
import { TitleCasePipe } from '@angular/common';

import { AuthService } from 'src/app/services/authentication/auth.service';
import { UserService } from 'src/app/services/user/user.service';
import { UserProfileService } from 'src/app/services/user-profile/user-profile.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { User } from 'src/app/core/models/User';
import { Role } from 'src/app/core/models/Role';
import { UserProfile } from 'src/app/core/models/UserProfile';
import { Gender } from 'src/app/core/enum/Gender';

import { DATATABLE_FR } from 'src/app/core/config/datatable-fr';

declare var $: any;

@Component({
  selector: 'app-user',
  templateUrl: './user.component.html',
  styleUrls: ['./user.component.css']
})
export class UserComponent {
  roles: Role[] = [];
    all_roles: Role[] = [];
    error: string = '';
    users: User[] = [];
    profiles: UserProfile[] = [];
    roleNames = ["ROLE_SUPADMIN", "ROLE_ADMIN", "ROLE_CUSTOMER", "ALL"];
    nameUser!: string;
    username!: string;
    roleName!: string;

    selectedDetailUser: User | null = null;

    userPublicId!: string;
    profilePublicId!: string;
    statusInfo!: string;

    dataTable: any;

    titleCasePipe = new TitleCasePipe();

    genders = Object.values(Gender);

    setting$ = this.settingService.setting$;
    isAdmin$ = this.authService.isAdmin$;
    isSupAdmin$ = this.authService.isSupAdmin$;
    currentUser$ = this.authService.currentUser$;

    constructor(
      private titleService: Title,
      private userService: UserService,
      private profileService: UserProfileService,
      private settingService: SettingService,
      private authService: AuthService
    ) {
      this.settingService.setting$.subscribe(setting => {
        if (setting?.nameApp) {
          this.titleService.setTitle(`Utilisateurs | ${setting.nameApp}`);
        }
      });
    }

    ngOnInit(){
      this.fetchUsers();
      this.getAllRoles();
      this.loadProfilesByReasonRemovalNot();
    }

    isCurrentUser(user: User, currentUser: User | null): boolean {
      return user.publicId === currentUser?.publicId;
    }

    openUserModal(roleName: string): void {

        this.fetchUsers();
    }

    /**
      * Chargement des clients
       * + destruction de l'ancien DataTable
       * + réinitialisation après le rendu Angular
    */

    fetchUsers(): void {
      this.userService.getUsers().subscribe({
          next: (data: User[]) => {

            this.users = data;

            // Détruire l'ancienne instance
            if ($.fn.DataTable.isDataTable('#datatablesSimple')) {
              $('#datatablesSimple').DataTable().destroy();
            }

            const rows = this.users.map(user => {

              let enabledHtml = `
                <button
                    type="button"
                    class="btn btn-sm btn-outline-success enabled-btn"
                    data-id="${user.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-check-circle"></i>
                </button>
              `;

              if (!user.enabled){
                enabledHtml = `
                  <button
                      type="button"
                      class="btn btn-sm btn-outline-danger enabled-btn"
                      data-id="${user.publicId}"
                      title="Voir les détails">
                      <i class="fa fa-remove"></i>
                  </button>
                `;
              }


            if (this.authService.isSupAdmin()){

              const actionHtml =  `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${user.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-warning role-btn"
                    data-id="${user.publicId}"
                    title="Modifier">
                    <i class="fa fa-user"></i>
                  </button>

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-danger delete-btn"
                    data-id="${user.publicId}"
                    title="Supprimer">
                    <i class="fa fa-trash"></i>
                  </button>

                </div>
              `;
              return [
                user.userProfile.lastName?.toUpperCase() ?? '',
                this.titleCasePipe.transform(user.userProfile.firstName ?? ''),
                user.username ?? '',
                this.titleCasePipe.transform(user.userProfile.gender ?? ''),
                user.email ?? '',
                user.userProfile.profession ?? '',
                enabledHtml,
                actionHtml
              ]
            }else{
              const actionHtml =  `
                <div class="d-flex justify-content-center gap-1">

                  <button
                    type="button"
                    class="btn btn-sm btn-outline-info detail-btn"
                    data-id="${user.publicId}"
                    title="Voir les détails">
                    <i class="fa fa-eye"></i>
                  </button>
              `;
              return [
                user.userProfile.lastName?.toUpperCase() ?? '',
                this.titleCasePipe.transform(user.userProfile.firstName ?? ''),
                user.username ?? '',
                this.titleCasePipe.transform(user.userProfile.gender ?? ''),
                user.email ?? '',
                user.userProfile.profession ?? '',
                actionHtml
              ]
            }

          });

            this.dataTable = $('#datatablesSimple').DataTable({
              data: rows,
              language: DATATABLE_FR,
              pageLength: 10,
              lengthMenu: [5, 10, 25, 50],
              searching: true,
              ordering: true,
              destroy: true
            });

            console.log(
              'DataTable actualisé avec',
              this.users.length,
              'user'
            );

            // Brancher les événements sur les boutons
            this.initDataTableEvents();
          },

          error: (err) => {
            console.error('Erreur récupération users :', err);
            this.error = err.message;
          }
        });
      }

    private initDataTableEvents(): void {

        // Supprimer les anciens événements
        $('#datatablesSimple tbody').off('click', '.enabled-btn');
        $('#datatablesSimple tbody').off('click', '.delete-btn');
        $('#datatablesSimple tbody').off('click', '.role-btn');
        $('#datatablesSimple tbody').off('click', '.detail-btn');

        // DELETE
        $('#datatablesSimple tbody').on(
          'click',
          '.enabled-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const user = this.users.find(
              u => u.publicId === publicId
            );

            if (user) {
              this.openUpadateEnabledModal(user);
            }
          }
        );

        // DELETE
        $('#datatablesSimple tbody').on(
          'click',
          '.delete-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const user = this.users.find(
              u => u.publicId === publicId
            );

            if (user) {
              this.openDeleteModal(user);
            }
          }
        );

        // UPDATE
        $('#datatablesSimple tbody').on(
          'click',
          '.role-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            this.getRoles(publicId);
          }
        );

        // DETAIL
        $('#datatablesSimple tbody').on(
          'click',
          '.detail-btn',
          (event: any) => {

            const publicId = $(event.currentTarget).attr('data-id');

            if (!publicId) {
              return;
            }

            const user = this.users.find(
              c => c.publicId === publicId
            );

            if (user) {
              this.openDetailUserModal(user);
            }
          }
        );
    }


    // Ouvrir la modale de prise de décison de la suppression de compte d'un memebre
    openResponseReasonRemovalModal(profile: UserProfile) {

      this.profilePublicId = profile.publicId!;
      // Récuperer le membre à supprimer
      this.userService.getUserById(profile.userId).subscribe({
        next: (user)  => {
          this.selectedDetailUser = user;
          this.showModal('openResponseReasonRemovalModal');
        },
        error: (err) => console.error(err)
      });

    }

    updateDecisionReasonRemoval() {
        const userProfileReasonRemoval = {
          reasonRemoval: 'JE_SUIS_INTERESSE'
        }
        this.profileService.updateReasonRemoval(
          this.profilePublicId,
          userProfileReasonRemoval).subscribe({

          next: (up) => {
            this.statusInfo = 'La décision de la suppression du compte prise avec succès.'
            this.loadProfilesByReasonRemovalNot();
            this.hideModal('openResponseReasonRemovalModal');
            $("#infoModal").modal("show");
          },

          error: (err) => {
            console.error(err);
            this.error = err.message;
          }

        });
    }

    getAllRoles(){
      this.userService.getAllRoles().subscribe({
        next: (data) => {
          this.all_roles = data;
        },
        error: (err) => console.error(err)
      })
    }

    getRoles(userPublicId: string) {
      this.userService.getUser(userPublicId).subscribe({
        next: (data) => {
          this.userPublicId = data.publicId!;
          this.username = data.username;
          if ( data.userProfile.lastName || data.userProfile.firstName){
            this.nameUser = data.userProfile.lastName+" "+data.userProfile.firstName;
          }
          this.roles = data.roles ?? [];
          this.showModal('roleModal');
        },
        error: (err) => console.error(err)
      });
    }

    openDetailUserModal(user: User) {
      this.selectedDetailUser = user;
      this.showModal('detailModal');
    }

    openUpadateEnabledModal(user: User){
      this.selectedDetailUser = user;
      this.showModal('enabledUserModal');
    }

    updateEbnabledUser(publicId: string){
      this.userService.updateEnabledUser(publicId).subscribe({
        next: (any) => {
          this.fetchUsers();
          this.statusInfo = "Droit d'accès modifié avec succès";
          this.hideModal('enabledUserModal');
          this.showModal('infoModal');
        },
        error: (err) => console.error(err)
      });
    }

    openDeleteModal(user: User){
      this.selectedDetailUser = user;
      this.showModal('deleteUserModal');
    }

    deleteUser(publicId: string){
      this.userService.deleteUser(publicId).subscribe({
        next: () => {
          this.fetchUsers();
          this.statusInfo = "Utilisateur supprimé avec succès";
          this.showModal('infoModal');
        },
        error: (err) => console.error(err)
      });
    }

    openDeleteRoleToUserModal(roleName: string){
      this.roleName = roleName;
      this.showModal('deleteRoleToUserModal');
    }

    deleteRoleToUser(roleName: string){
      this.userService.removeRoleToUser(this.userPublicId, roleName).subscribe({
        next: (data) => {
          this.getRoles(data.publicId!);
          this.fetchUsers();
          this.hideModal('deleteRoleToUserModal');
          this.statusInfo = "Role suprimé à l'utilisateur avec succès";
          this.showModal('infoModal');
        },
        error: (err) => console.log(err)
      })
    }

    openAddRoleToUserModal() {
      this.showModal('addRoleToUserModal');
    }

    addRoleToUser(roleName: string): void {

      this.userService.addRoleToUser(this.userPublicId, roleName).subscribe({
        next: (user) => {
          this.getRoles(user.publicId!)
          this.fetchUsers();
          this.statusInfo = "Rôle ajouté à l'utilisateur avec succès";
          this.showModal('infoModal');
        },
        error: (err) => console.error(err)
      });
    }

    loadProfilesByReasonRemovalNot(){
      this.profileService.getProfilesByReasonRemovalNot().subscribe({
        next: (data) => {
        },
        error: (error) => {
          console.error('Erreur lors de la récupération des profils', error);
        }
      });
    }

  /**
   * Afficher une modale Bootstrap
   */
  private showModal(id: string) {
    $('#' + id).modal('show');
  }

  /**
   * Cacher une modale Bootstrap
   */
  private hideModal(id: string) {
    $('#' + id).modal('hide');
  }
}
