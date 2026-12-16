
import apiClient from "./http";

export interface LoginRequest{
    email: string;
    password: string;
}
export interface RegisterRequest{
    username: string;
    email: string;
    password: string;

}
export interface LoginResponse{
    accessToken: string;
    tokenType: string;
    userId: number;
    username: string;
    email:string;
}

export interface UserResponse {
    id: number;
    username: string;
    email: string;
}

export const authApi = {
    register:(data: RegisterRequest) => {
        return apiClient.post<UserResponse>("/auth/register", data);
    },
    login: (data: LoginRequest) => {
        return apiClient.post<LoginResponse>("/auth/login", data);
    }
}