package org.example.javafx;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyUserTest {

    private MyUser user;

    @BeforeEach
    void setUp() {
        user = new MyUser(1L, "testUser", "testPassword");
    }

    @Test
    void getId() {
        assertEquals(1L, user.getId());
    }

    @Test
    void setId() {
        user.setId(2L);
        assertEquals(2L, user.getId());
    }

    @Test
    void getLogin() {
        assertEquals("testUser", user.getLogin());
    }

    @Test
    void setLogin() {
        user.setLogin("newUser");
        assertEquals("newUser", user.getLogin());
    }

    @Test
    void getPassword() {
        assertEquals("testPassword", user.getPassword());
    }

    @Test
    void setPassword() {
        user.setPassword("newPassword");
        assertEquals("newPassword", user.getPassword());
    }

    @Test
    void testToString() {
        String expected = "1:testUser:testPassword";
        assertEquals(expected, user.toString());
    }

    @Test
    void fromString() {
        String validString = "1:testUser:testPassword";
        MyUser parsedUser = MyUser.fromString(validString);

        assertNotNull(parsedUser);
        assertEquals(1L, parsedUser.getId());
        assertEquals("testUser", parsedUser.getLogin());
        assertEquals("testPassword", parsedUser.getPassword());

        assertNull(MyUser.fromString(null));
        assertNull(MyUser.fromString(""));
        assertNull(MyUser.fromString("invalid:format"));
        assertNull(MyUser.fromString("abc:user:pass"));
        assertNull(MyUser.fromString("1::pass"));
        assertNull(MyUser.fromString("1:user:"));
    }

    @Test
    void defaultConstructor() {
        MyUser emptyUser = new MyUser();
        assertNotNull(emptyUser);
        assertEquals(0L, emptyUser.getId());
        assertNull(emptyUser.getLogin());
        assertNull(emptyUser.getPassword());
    }

    @Test
    void testConstructorWithLoginPassword() {
        MyUser user = new MyUser("loginOnly", "passwordOnly");
        assertEquals(0L, user.getId());
        assertEquals("loginOnly", user.getLogin());
        assertEquals("passwordOnly", user.getPassword());
    }

    @Test
    void testConstructorWithIdLoginPassword() {
        MyUser user = new MyUser(3L, "loginOnly", "passwordOnly");
        assertEquals(3L, user.getId());
        assertEquals("loginOnly", user.getLogin());
        assertEquals("passwordOnly", user.getPassword());
    }
}