package com.megasupply.pos_backend.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        generateHash("ADMIN", encoder);
        generateHash("CASHIER", encoder);
    }

    private static void generateHash(
            String role,
            BCryptPasswordEncoder encoder) {

        JPasswordField field = new JPasswordField();

        int result = JOptionPane.showConfirmDialog(
                null,
                field,
                "Enter new " + role + " password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        char[] password = field.getPassword();
        field.setText("");

        try {
            int byteLength = StandardCharsets.UTF_8
                    .encode(CharBuffer.wrap(password))
                    .remaining();

            if (password.length < 12 || byteLength > 72) {
                System.out.println(
                        role + ": Use at least 12 characters "
                                + "and no more than 72 UTF-8 bytes."
                );
                return;
            }

            String hash = encoder.encode(
                    CharBuffer.wrap(password)
            );

            System.out.println("==========================");
            System.out.println(role + " PASSWORD HASH:");
            System.out.println(hash);
            System.out.println(
                    "Verification: " +
                            encoder.matches(
                                    CharBuffer.wrap(password), hash
                            )
            );
            System.out.println("==========================");

        } finally {
            Arrays.fill(password, '\0');
        }
    }
}