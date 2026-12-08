import { Component } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { NgForm } from '@angular/forms';
import { SettingService } from 'src/app/services/setting/setting.service';
import { ContactService } from 'src/app/services/contact/contact.service';
import { Contact } from 'src/app/core/models/Contact';
import { CustomerService } from 'src/app/services/customer/customer.service';

declare var $: any;

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent {
    error: string = '';

    setting$ = this.settingService.setting$;

    contact: Contact = {
      'lastName': '',
      'firstName': '',
      'email': '',
      'phone': '',
      'status': 0,
      'message': ''
    }

    constructor(
      private titleService: Title,
      private settingService: SettingService,
      private contactservice: ContactService,
      private customerService: CustomerService){
        this.settingService.setting$.subscribe(setting => {
          if (setting?.nameApp) {
            this.titleService.setTitle(`Accueil | ${setting.nameApp}`);
          }
        });
      }

    ngOnInit(){
      this.customerService.customerLogout();
    }

    addContact(form: NgForm){

      if (form.invalid) return;

      this.contactservice.addContact(this.contact).subscribe(
        data => {
            form.resetForm({
              'lastName': '',
              'firstNme': '',
              'email': '',
              'phone': '',
              'message': ''
            });

            $('#info-modal').modal('show');
        }
      )
    }
}
