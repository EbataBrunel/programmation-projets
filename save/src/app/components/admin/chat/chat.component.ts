import {
  Component,
  ElementRef,
  ViewChild,
  OnDestroy
} from '@angular/core';

import { Subscription, interval } from 'rxjs';
import { Title } from '@angular/platform-browser';
import { Modal } from 'bootstrap';
import { ChatService } from 'src/app/services/chat/chat.service';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { Conversation } from 'src/app/core/models/Conversation';
import { Chat } from 'src/app/core/models/Chat';
import { Customer } from 'src/app/core/models/Customer';
import { CustomerService } from 'src/app/services/customer/customer.service';
import { ReceiverType } from 'src/app/core/enum/ReceiverType';

declare var $: any;

@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent implements OnDestroy{

  chats: Chat[] = [];
  conversations: Conversation[] = [];
  customers: Customer[] = [];

  currentUserId = 0;
  selectedCustomerId!: number|null;
  selectedUserName!: string;
  selectedUserPhoto!: string;
  customerId!: number|null;
  error: string = '';
  newMessage = "";

  receiverType: ReceiverType | null = null;

  @ViewChild('messagesContainer')
  private messagesContainer!: ElementRef<HTMLElement>;

  private pollingSubscription?: Subscription;
  private modalElement?: HTMLElement;

  setting$ = this.settingService.setting$;

  constructor(
    private titleService: Title,
    private chatService: ChatService,
    private auth: AuthService,
    private customerService: CustomerService,
    private settingService: SettingService
  ){
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Chats | ${setting.nameApp}`);
      }
    });
  }

  ngOnInit(){

     // Charger l'utilisateur connecté
    this.auth.getCurrentUser().subscribe({
      next: (data) => {
        this.currentUserId = data.id;
      },
      error: (err) => console.error(err)
    });

    this.loadConversations();
  }

  private startChatPolling(): void {
    this.stopChatPolling();

    this.pollingSubscription = interval(2000).subscribe(() => {
      const customerId = this.selectedCustomerId;

      if (customerId == null) {
        return;
      }

      this.chatService
        .getAdvisorConversation(customerId)
        .subscribe({
          next: data => {
            const oldLastId = this.chats.length
              ? this.chats[this.chats.length - 1].publicId
              : null;

            const newLastId = data.length
              ? data[data.length - 1].publicId
              : null;

            const changed =
              this.chats.length !== data.length ||
              oldLastId !== newLastId;

            if (changed) {
              this.chats = data;
              this.scrollToBottom();
            }

            this.loadConversations();

            this.chatService.markAsRead().subscribe({
              error: err => console.error(err)
            });
          },
          error: err => console.error(err)
        });
    });
  }

  private stopChatPolling(): void {
    this.pollingSubscription?.unsubscribe();
    this.pollingSubscription = undefined;
  }


  private scrollToBottom(): void {
    requestAnimationFrame(() => {
      requestAnimationFrame(() => {
        const element = this.messagesContainer?.nativeElement;

        if (element) {
          element.scrollTop = element.scrollHeight;
        }
      });
    });
  }

  getCustomers(){
    this.customerService.getCustomersByAdvisor().subscribe({
      next: (data) => {
        this.customers = data;
      },
      error: (err) => console.log(err)
    });
  }

  openCustomerModal(){
    this.selectedCustomerId = null;
    this.customerId = null;
    this.getCustomers();
    this.showModal('customerModal');
  }

  onCustomerChange(event: globalThis.Event) {

    const value = (event.target as HTMLSelectElement).value;

    // Réinitialiser le select des événements
    //this.contributionForm.get('eventId')?.reset();

    if (value !== null) {

      this.selectedCustomerId = Number(value);

    }else {
      this.selectedCustomerId = null;
    }
  }

  loadConversations(){

    this.chatService.getAllAdvisorConversation().subscribe({
      next:data => {
        this.conversations = data;
      },
      error: err => this.error = err.message
    });

  }

  openConversation(conversation: Conversation): void {
    this.stopChatPolling();

    this.newMessage = '';
    this.chats = [];

    this.selectedCustomerId = conversation.userId;
    this.selectedUserName = conversation.userName;
    this.selectedUserPhoto = conversation.userPhoto;

    this.chatService
      .getAdvisorConversation(this.selectedCustomerId)
      .subscribe({
        next: data => {
          this.chats = data;

          this.chatService.markAsRead().subscribe({
            next: () => {
              this.loadConversations();
              this.showModal('conversationModal');
              this.startChatPolling();
            },
            error: err => {
              this.error = err.message;
              this.showModal('conversationModal');
              this.startChatPolling();
            }
          });
        },
        error: err => this.error = err.message
      });
  }

  send(): void {
    const content = this.newMessage.trim();

    if (!content || this.selectedCustomerId == null) {
      return;
    }

    const chat: Chat = {
      customerId: this.selectedCustomerId,
      content
    };

    this.chatService.sendAsAdvisor(chat).subscribe({
      next: msg => {
        this.chats = [...this.chats, msg];
        this.newMessage = '';

        this.loadConversations();
        this.scrollToBottom();
      },
      error: err => {
        this.error = err.message;
      }
    });
  }

  isMine(chat:Chat): boolean{

    return chat.receiverId === this.currentUserId;

  }

  deleteChat(chat: Chat) {

      if (!confirm("Supprimer ce message ?")) {
        return;
      }

      const backup = [...this.chats];

      this.chats = this.chats.filter(
        m => m.publicId !== chat.publicId
      );

      this.chatService.deleteChat(chat.publicId!)
          .subscribe({

            error: () => {

              this.chats = backup;

              alert("La suppression a échoué.");

            }

      });

  }

  private showModal(id: string): void {
    const element = document.getElementById(id);

    if (!element) {
      return;
    }

    this.modalElement = element;

    if (id === 'conversationModal') {
      element.addEventListener(
        'shown.bs.modal',
        () => this.scrollToBottom(),
        { once: true }
      );
    }

    const modal = Modal.getOrCreateInstance(element);
    modal.show();
  }

  private hideModal(id: string) {
    $('#' + id).modal('hide');
  }

  ngOnDestroy(): void {
    this.stopChatPolling();
  }

}
