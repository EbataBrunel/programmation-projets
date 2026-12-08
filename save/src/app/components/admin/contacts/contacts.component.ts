import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Modal } from 'bootstrap';
import { switchMap } from 'rxjs';
import { formatDate } from '@angular/common';
import { ContactService } from 'src/app/services/contact/contact.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { Contact } from 'src/app/core/models/Contact';
import { ContactGroupByDate } from 'src/app/core/models/ContactBroupByDate';
import { UpdateContactStatusRequest } from 'src/app/core/models/UpdateContactStatusRequest';
import { AuthService } from 'src/app/services/authentication/auth.service';

@Component({
  selector: 'app-contacts',
  templateUrl: './contacts.component.html',
  styleUrls: ['./contacts.component.css']
})
export class ContactsComponent {
contacts: Contact[] = [];
  groupedContacts: ContactGroupByDate[] = [];
  updateContact : UpdateContactStatusRequest = {
    'status': 2
  }

  totalContactStatus: number = 0;
  selectedContact: any = null;

  contactLastname = '';
  contactFirstname = '';
  contactPhone = '';
  contactMessage = '';
  contactEmail = '';

  setting$ = this.settingService.setting$;
  isAdmin$ = this.authService.isAdmin$;
  isSupAdmin$ = this.authService.isSupAdmin$;

  constructor(
    private titleService: Title,
    private contactService: ContactService,
    private settingService: SettingService,
    private authService: AuthService
  ){
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Contacts | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit() {
    this.loadContacts();
  }

  loadContacts() {
    this.contactService.updateAllStatus().pipe(
      switchMap((res) => {
          return this.contactService.getContacts();
      })
    ).subscribe(data => {
      this.groupedContacts = data;
      this.getTotalContactStatus();
    });
  }

  public isToday(date: Date): boolean {
    const todayString = this.getToday();

    const dateObj = new Date(date);
    const dateString =
      dateObj.getFullYear() + '-' +
      String(dateObj.getMonth() + 1).padStart(2, '0') + '-' +
      String(dateObj.getDate()).padStart(2, '0');

    return dateString === todayString;
  }

  public getToday(): string {
    const today = new Date();

    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  //
  public getToday2(): string {
    return formatDate(new Date(), 'yyyy-MM-dd', 'en');
  }

  public isToday2(date: Date): boolean {
    const today = formatDate(new Date(), 'yyyy-MM-dd', 'en');
    const itemDate = formatDate(date, 'yyyy-MM-dd', 'en');
    return today === itemDate;
  }

  openDetail(publicId: string){
    this.contactService.getContact(publicId).pipe(
      switchMap((data) => {

        this.contactLastname = data.lastName;
        this.contactFirstname = data.firstName;
        this.contactPhone = data.phone;
        this.contactMessage = data.message;
        this.contactEmail = data.email;

        return this.contactService.updateStatus(data.publicId!, this.updateContact)
      })
    ).subscribe({
      next: (res) => {
        this.loadContacts();
        this.getTotalContactStatus();
        this.showModal('detailModal');
      },
      error: (err) => console.log(err)
    });

  }

  getTotalContactStatus(){
    this.contactService.getCountContactStatus(1).subscribe(data => {
      this.totalContactStatus = data;
    });
  }

  openDeleteModal(contact: any) {
    this.selectedContact = contact;

    // Initialisation de la modal Bootstrap
    const modalElement = document.getElementById('deleteModal');
    if (modalElement) {
      this.showModal('deleteModal');
    }
  }

  deleteContact(publicId:string){
    this.contactService.deleteContact(publicId).subscribe(
          data=>{
            this.hideModal('deleteModal')
             this.loadContacts();
          }
    );
  }

  /**
   * Afficher une modale Bootstrap
   */
  private showModal(id: string): void {

    const element = document.getElementById(id);

    if (element) {

      const modal = new Modal(element);

      modal.show();
    }
  }

  /**
   * Cacher une modale Bootstrap
   */
  private hideModal(id: string): void {

    const element = document.getElementById(id);

    if (element) {

      const modal = Modal.getInstance(element);

      if (modal) {
        modal.hide();
      }
    }
  }
}
