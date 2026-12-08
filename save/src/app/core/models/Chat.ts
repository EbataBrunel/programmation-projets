import { ReceiverType } from "../enum/ReceiverType";
import { MessageStatus } from "./Message";

export interface Chat {

  id?: number;

  publicId?: string;

  userId?: number;

  customerId: number;

  receiverId?: number;

  content: string;

  status?: MessageStatus;

  sentAt?: Date;

  receiverType?: ReceiverType;
}
