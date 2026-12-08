import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/app/environments/environment';
import { Chat } from 'src/app/core/models/Chat';
import { Conversation } from 'src/app/core/models/Conversation';

@Injectable({
  providedIn: 'root'
})
export class ChatService {

  private readonly apiUrl = `${environment.apiUrl}/chats`;

  constructor(
    private http: HttpClient
  ) {}

  /**
   * Client -> Conseiller
   */
  sendAsCustomer(
    chat: Chat
  ): Observable<Chat> {

    return this.http.post<Chat>(
      `${this.apiUrl}/public/customer`,
      chat
    );
  }

  /**
   * Conseiller -> Client
   */
  sendAsAdvisor(
    chat: Chat
  ): Observable<Chat> {

    return this.http.post<Chat>(
      `${this.apiUrl}/advisor`,
      chat
    );
  }

  /**
   * Client récupère sa conversation.
   */
  getCustomerConversation(
    customerId: number
  ): Observable<Chat[]> {

    return this.http.get<Chat[]>(
      `${this.apiUrl}/public/customer/${customerId}`
    );
  }

  /**
   * Conseiller récupère la conversation avec un client.
   */
  getAdvisorConversation(
    customerId: number
  ): Observable<Chat[]> {

    return this.http.get<Chat[]>(
      `${this.apiUrl}/advisor/${customerId}`
    );
  }

  /**
   * Conseiller récupère tous les conversation avec ces clients.
   */
  getAllAdvisorConversation(): Observable<Conversation[]> {

    return this.http.get<Conversation[]>(
      `${this.apiUrl}/advisor/all-conversation`
    );
  }

  /**
   * Marquer les Chats comme lus.
   */
  markAsReadCustomer(
    customerId: number
  ): Observable<void> {

    return this.http.patch<void>(
      `${this.apiUrl}/public/customer/read/${customerId}`,
      {}
    );
  }

   /**
   * Marquer les Chats comme lus.
   */
  markAsRead(): Observable<void> {

    return this.http.patch<void>(
      `${this.apiUrl}/advisor/read`,
      {}
    );
  }

  /**
   * Compter le nombre de chat non lus.
   */
  countUnread():Observable<number>{
      return this.http.get<number>(`${this.apiUrl}/advisor/unread`);
  }

  /**
   * Compter le nombre de chat non lus.
   */
  countUnreadCustomer(receiverId: number):Observable<number>{
      return this.http.get<number>(
        `${this.apiUrl}/public/customer/unread/${receiverId}`
      );
  }

  deleteChat(publicId: string) {

    return this.http.delete<void>(
        `${this.apiUrl}/${publicId}`
    );

  }
}
