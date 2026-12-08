
import {
  Component,
  OnInit,
  ElementRef,
  ViewChild,
  OnDestroy,
  AfterViewChecked
} from '@angular/core';

import { Chat } from 'src/app/core/models/Chat';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ChatService } from 'src/app/services/chat/chat.service';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { SettingService } from 'src/app/services/setting/setting.service';

import { interval, Subscription } from 'rxjs';
import { exhaustMap, startWith, take } from 'rxjs/operators';
import { Title } from '@angular/platform-browser';

@Component({
  selector: 'app-chat-customer',
  templateUrl: './chat-customer.component.html',
  styleUrls: ['./chat-customer.component.css']
})
export class ChatCustomerComponent
  implements OnInit, OnDestroy, AfterViewChecked {

  chats: Chat[] = [];
  content = '';
  chatForm!: FormGroup;
  customerId!: number;

  @ViewChild('messagesContainer')
  private messagesContainer!: ElementRef<HTMLElement>;

  setting$ = this.settingService.setting$;
  customer$ = this.customerService.customer$;

  private pollingSubscription?: Subscription;

  constructor(
    private titleService: Title,
    private fb: FormBuilder,
    private chatService: ChatService,
    private customerService: CustomerService,
    private settingService: SettingService
  ) {
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`${setting.nameApp} | Chats`);
      }
    });
  }

  ngOnInit(): void {
    this.initChat();
    this.loadChats();
  }

  ngOnDestroy(): void {
    // Arrêter l'actualisation quand on quitte la page.
    this.pollingSubscription?.unsubscribe();
  }

  initChat(): void {
    this.chatForm = this.fb.group({
      content: ['', [
        Validators.required,
        Validators.minLength(1)
      ]]
    });
  }

  private scrollToBottom(): void {
    if (!this.messagesContainer) {
      return;
    }

    const element = this.messagesContainer.nativeElement;
    element.scrollTop = element.scrollHeight;
  }

  ngAfterViewChecked(): void {
    this.scrollToBottom();
  }


  loadChats(): void {
    this.customer$.subscribe({
      next: (customer) => {
        if (!customer || !customer.id) {
          console.error('Aucun client connecté.');
          return;
        }

        this.customerId = customer.id;

        // Charger immédiatement les messages existants.
        this.chatService
          .getCustomerConversation(this.customerId)
          .subscribe({
            next: (chats) => {
              console.log('Messages reçus :', chats);

              this.chats = chats ?? [];
              this.markAsRead(this.customerId);

              // Démarrer l'actualisation après le chargement initial.
              this.startPolling();
            },
            error: (err) => {
              console.error('Erreur chargement des messages :', err);
            }
          });
      },
      error: (err) => {
        console.error('Erreur récupération client :', err);
      }
    });
  }


  private startPolling(): void {
    // Empêcher plusieurs actualisations simultanées.
    this.pollingSubscription?.unsubscribe();

    this.pollingSubscription = interval(2000).subscribe(() => {
      if (!this.customerId) {
        return;
      }

      this.chatService
        .getCustomerConversation(this.customerId)
        .subscribe({
          next: (chats) => {
            if (!chats) {
              return;
            }

            const oldLastId = this.chats.length
              ? this.chats[this.chats.length - 1].id
              : null;

            const newLastId = chats.length
              ? chats[chats.length - 1].id
              : null;

            const changed =
              chats.length !== this.chats.length ||
              oldLastId !== newLastId;

            if (changed) {
              this.chats = [...chats];
              this.markAsRead(this.customerId);
            }
          },
          error: (err) => {
            console.error('Erreur actualisation :', err);
          }
        });
    });
  }


  markAsRead(customerId: number): void {
    if (!customerId) {
      return;
    }

    this.chatService.markAsReadCustomer(customerId).subscribe({
      error: (err) => {
        console.error(
          'Erreur marquage messages lus :',
          err
        );
      }
    });
  }

  send(): void {
    if (!this.customerId || !this.content.trim()) {
      return;
    }

    const request: Chat = {
      content: this.content.trim(),
      customerId: this.customerId
    };

    this.chatService.sendAsCustomer(request).subscribe({
      next: (chat) => {
        // Afficher immédiatement le message envoyé.
        this.chats = [...this.chats, chat];
        this.content = '';

        // Repositionner sur le dernier message.
        setTimeout(() => this.scrollToBottom());
      },
      error: (err) => {
        console.error('Erreur envoi du message :', err);
      }
    });
  }
}
