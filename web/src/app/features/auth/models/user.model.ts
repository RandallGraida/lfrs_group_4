export interface UserModel {
  id: number;
  name: string;
  email: string;
  password?: string;
  role?: string;
  studentNo?: string | null;
  program?: string | null;
  section?: string | null;
  avatarPath?: string | null;
}
