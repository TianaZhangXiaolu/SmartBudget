
import { defineStore } from "pinia";
import { ref, computed } from "vue";
import { authApi } from "../api/authApi";
import type {
    LoginRequest,
    LoginResponse,
    RegisterRequest,
    UserResponse
} from "../api/authApi";

export const useAuthStore = defineStore("auth", () => {

    // State
    const token = ref<string | null>(
        localStorage.getItem("accessToken")
    );

    const user = ref<UserResponse | null>(
        JSON.parse(localStorage.getItem("user") || "null")
    );

    // Getters
    const isAuthenticated = computed(() => !!token.value);

    // Actions
    async function login(data: LoginRequest) {
        const response = await authApi.login(data);
        const loginData: LoginResponse = response.data;

        token.value = loginData.accessToken;

        user.value = {
            id: loginData.userId,
            username: loginData.username,
            email: loginData.email
        };

        localStorage.setItem("accessToken", loginData.accessToken);
        localStorage.setItem("user", JSON.stringify(user.value));
    }

    async function register(data: RegisterRequest) {
        const response = await authApi.register(data);
        return response.data;
    }

    function logout() {
        token.value = null;
        user.value = null;

        localStorage.removeItem("accessToken");
        localStorage.removeItem("user");
    }

    return {
        token,
        user,
        isAuthenticated,
        login,
        register,
        logout
    };
});
