import {
  Component,
  ElementRef,
  ViewChild,
  OnDestroy
} from '@angular/core';

import { Subscription, interval } from 'rxjs';
import { Title } from '@angular/platform-browser';
import { Modal } from 'bootstrap';
import { MessageService } from 'src/app/services/message/message.service';
import { AuthService } from 'src/app/services/authentication/auth.service';
import { UserService } from 'src/app/services/user/user.service';
import { SettingService } from 'src/app/services/setting/setting.service';
import { Message } from 'src/app/core/models/Message';
import { MessageRequest } from 'src/app/core/models/MessageRequest';
import { Conversation } from 'src/app/core/models/Conversation';
import { User } from 'src/app/core/models/User';

@Component({
  selector: 'app-message',
  templateUrl: './message.component.html',
  styleUrls: ['./message.component.css']
})
export class MessageComponent  implements OnDestroy{
  messages: Message[] = [];
  conversations: Conversation[] = [];
  users: User[] = [];

  currentUserId = 0;
  selectedUserId!: number|null;
  selectedUserName!: string;
  selectedUserPhoto!: string;
  userId!: number|null;
  error: string = '';
  newMessage = "";

  @ViewChild('messagesContainer')
  messagesContainer!: ElementRef<HTMLElement>;

  private pollingSubscription?: Subscription;
  private conversationsSubscription?: Subscription;


  setting$ = this.settingService.setting$;

  message: MessageRequest = {
    senderId: 0,
    receiverId: 0,
    content: ''
  };


  constructor(
    private titleService: Title,
    private messageService: MessageService,
    private auth: AuthService,
    private userService: UserService,
    private settingService: SettingService
  ){
    this.settingService.setting$.subscribe(setting => {
      if (setting?.nameApp) {
        this.titleService.setTitle(`Messages | ${setting.nameApp}`);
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

  private startMessagePolling(): void {
    // Éviter plusieurs abonnements simultanés
    this.stopMessagePolling();

    this.pollingSubscription = interval(2000).subscribe(() => {
      if (this.selectedUserId == null) {
        return;
      }

      this.messageService
        .getConversation(this.selectedUserId)
        .subscribe({
          next: (data) => {
            // Détecter l'arrivée de nouveaux messages
            const oldLastId =
              this.messages.length > 0
                ? this.messages[this.messages.length - 1].publicId
                : null;

            const newLastId =
              data.length > 0
                ? data[data.length - 1].publicId
                : null;

            const hasChanged =
              this.messages.length !== data.length ||
              oldLastId !== newLastId;

            if (hasChanged) {
              this.messages = data;
              this.scrollToBottom();
            }

            // Actualiser aussi la liste des conversations
            this.loadConversations();

            // Marquer comme lus les messages reçus
            this.messageService
              .markAsRead(this.selectedUserId!)
              .subscribe({
                error: err => console.error(err)
              });
          },
          error: err => console.error(err)
        });
    });
  }

  private stopMessagePolling(): void {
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

  getUsers(){
    this.userService.getUsers().subscribe({
      next: (data) => {
        this.users = data.filter(user => user.id !== Number(this.currentUserId));
      },
      error: (err) => console.log(err)
    });
  }

  openUserModal(){
    this.selectedUserId = null;
    this.userId = null;
    this.getUsers();
    this.showModal('usersModal');
  }

  onUserChange(event: globalThis.Event) {

    const value = (event.target as HTMLSelectElement).value;

    // Réinitialiser le select des événements
    //this.contributionForm.get('eventId')?.reset();

    if (value !== null) {

      this.selectedUserId = Number(value);

    }else {
      this.selectedUserId = null;
    }
  }

  loadConversations(){

    this.messageService.getConversations().subscribe({
      next:data => {
        this.conversations = data;
      },
      error: err => this.error = err.message
    });

  }

  openConversation(conversation: Conversation): void {
    this.stopMessagePolling();

    this.newMessage = '';
    this.messages = [];

    this.selectedUserId = conversation.userId;
    this.selectedUserName = conversation.userName;
    this.selectedUserPhoto = conversation.userPhoto;

    this.messageService
      .getConversation(this.selectedUserId)
      .subscribe({
        next: data => {
          this.messages = data;

          this.messageService
            .markAsRead(this.selectedUserId!)
            .subscribe({
              next: () => {
                this.loadConversations();
                this.showModal('conversationModal');
                this.startMessagePolling();
              },
              error: err => {
                this.error = err.message;
                this.showModal('conversationModal');
                this.startMessagePolling();
              }
            });
        },
        error: err => this.error = err.message
      });
  }

  send(): void {
    const content = this.newMessage.trim();

    if (!content || !this.selectedUserId) {
      return;
    }

    this.messageService.sendMessage({
      senderId: this.currentUserId,
      receiverId: this.selectedUserId,
      content
    }).subscribe({
      next: msg => {
        this.messages = [...this.messages, msg];
        this.newMessage = '';

        this.loadConversations();
        this.scrollToBottom();

        this.hideModal('usersModal');
      },
      error: err => this.error = err.message
    });
  }

  isMine(message:Message){

      return message.senderId === this.currentUserId;

  }

  deleteMessage(message: Message) {

    if (!confirm("Supprimer ce message ?")) {
      return;
    }

    const backup = [...this.messages];

    this.messages = this.messages.filter(
      m => m.publicId !== message.publicId
    );

    this.messageService.deleteMessage(message.publicId)
        .subscribe({

          error: () => {

            this.messages = backup;

            alert("La suppression a échoué.");

          }

    });

  }

  /**
   * Afficher une modale Bootstrap
   */
  private showModal(id: string): void {
    const element = document.getElementById(id);

    if (!element) {
      return;
    }

    const modal = Modal.getOrCreateInstance(element);

    if (id === 'conversationModal') {
      element.addEventListener(
        'shown.bs.modal',
        () => {
          this.scrollToBottom();
        },
        { once: true }
      );
    }

    modal.show();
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

  ngOnDestroy(): void {
    this.stopMessagePolling();
    this.conversationsSubscription?.unsubscribe();
  }
}


