package com.example.waterrefilldraftv1;

public class AuthResponse {
    private boolean error;
    private String message;
    private User user;
    private String token;

    public boolean isError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }

    public String getToken() {
        return token;
    }

    public static class User {
        private int user_id;
        private String first_name;
        private String last_name;
        private String email;
        private String contact_no;
        private String username;

        public int getUserId() {
            return user_id;
        }

        public String getFirstName() {
            return first_name;
        }

        public String getLastName() {
            return last_name;
        }

        public String getEmail() {
            return email;
        }

        public String getContactNo() {
            return contact_no;
        }

        public String getUsername() {
            return username;
        }
    }
}