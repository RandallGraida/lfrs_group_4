import { UserModel } from './user.model';

export interface AuthSessionModel {
  user: UserModel;
  accessToken: string;
}
