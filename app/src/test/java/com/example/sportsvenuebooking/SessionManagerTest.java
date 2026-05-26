package com.example.sportsvenuebooking;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.utils.Constants;
import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SessionManagerTest {

    @Mock
    private Context mockContext;

    @Mock
    private SharedPreferences mockPrefs;

    @Mock
    private SharedPreferences.Editor mockEditor;

    private SessionManager sessionManager;
    private Gson gson;

    @Before
    public void setUp() {
        gson = new Gson();

        when(mockContext.getSharedPreferences(Constants.SP_NAME, Context.MODE_PRIVATE))
                .thenReturn(mockPrefs);
        when(mockPrefs.edit()).thenReturn(mockEditor);
        // Editor chaining: putString, remove, putBoolean, etc. return the editor itself
        when(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor);
        when(mockEditor.putBoolean(anyString(), anyBoolean())).thenReturn(mockEditor);
        when(mockEditor.remove(anyString())).thenReturn(mockEditor);
        when(mockEditor.clear()).thenReturn(mockEditor);

        sessionManager = new SessionManager(mockContext);
    }

    // ===================== saveUser / getCurrentUser =====================

    @Test
    public void saveUser_thenGetCurrentUser_returnsSameUser() {
        User user = new User("u1", "Test User", "13800138000", "password",
                null, null, null);
        sessionManager.saveUser(user);

        // Capture the JSON that was written to SharedPreferences
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockEditor).putString(eq(Constants.KEY_USER_JSON), valueCaptor.capture());
        String savedJson = valueCaptor.getValue();

        // Stub getString to return the captured JSON
        when(mockPrefs.getString(eq(Constants.KEY_USER_JSON), any())).thenReturn(savedJson);

        User retrieved = sessionManager.getCurrentUser();
        assertNotNull("Retrieved user should not be null", retrieved);
        assertEquals("User ID should match", "u1", retrieved.getId());
        assertEquals("User name should match", "Test User", retrieved.getName());
        assertEquals("User phone should match", "13800138000", retrieved.getPhone());
        assertEquals("User password should match", "password", retrieved.getPassword());
    }

    @Test
    public void saveUser_persistsCorrectJson() {
        User user = new User("u2", "Alice", "13900001111", "secret",
                null, null, null);
        sessionManager.saveUser(user);

        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockEditor).putString(eq(Constants.KEY_USER_JSON), valueCaptor.capture());

        String savedJson = valueCaptor.getValue();
        assertNotNull("Saved JSON should not be null", savedJson);
        assertTrue("Saved JSON should contain user ID", savedJson.contains("u2"));
        assertTrue("Saved JSON should contain user name", savedJson.contains("Alice"));
    }

    @Test
    public void getCurrentUser_invalidJson_returnsNull() {
        when(mockPrefs.getString(eq(Constants.KEY_USER_JSON), any()))
                .thenReturn("this is not valid json");

        User result = sessionManager.getCurrentUser();
        assertNull("Invalid JSON should result in null user", result);
    }

    @Test
    public void getCurrentUser_emptyString_returnsNull() {
        // TextUtils.isEmpty("") returns true
        when(mockPrefs.getString(eq(Constants.KEY_USER_JSON), any())).thenReturn("");

        User result = sessionManager.getCurrentUser();
        assertNull("Empty string should result in null user", result);
    }

    // ===================== clearUser =====================

    @Test
    public void clearUser_makesGetCurrentUserReturnNull() {
        // After clearing, getString should return null
        when(mockPrefs.getString(eq(Constants.KEY_USER_JSON), any())).thenReturn(null);

        sessionManager.clearUser();
        verify(mockEditor).remove(eq(Constants.KEY_USER_JSON));

        User result = sessionManager.getCurrentUser();
        assertNull("User should be null after clear", result);
    }

    // ===================== isLoggedIn =====================

    @Test
    public void isLoggedIn_whenNoUserSaved_returnsFalse() {
        // Default mock returns null for getString, so getCurrentUser returns null
        boolean loggedIn = sessionManager.isLoggedIn();
        assertFalse("Should not be logged in when no user saved", loggedIn);
    }

    @Test
    public void isLoggedIn_whenUserSaved_returnsTrue() {
        User user = new User("u3", "Bob", "13700002222", "pwd", null, null, null);
        String userJson = gson.toJson(user);
        when(mockPrefs.getString(eq(Constants.KEY_USER_JSON), any())).thenReturn(userJson);

        boolean loggedIn = sessionManager.isLoggedIn();
        assertTrue("Should be logged in when user is saved", loggedIn);
    }

    // ===================== Remember Password =====================

    @Test
    public void saveRememberPassword_storesAccountAndPassword() {
        sessionManager.saveRememberPassword("test@example.com", "mypassword");

        verify(mockEditor).putString(Constants.KEY_SAVED_ACCOUNT, "test@example.com");
        verify(mockEditor).putString(Constants.KEY_SAVED_PASSWORD, "mypassword");
        verify(mockEditor).putBoolean(Constants.KEY_REMEMBER_PWD, true);
    }

    @Test
    public void getSavedAccount_returnsStoredValue() {
        when(mockPrefs.getString(Constants.KEY_SAVED_ACCOUNT, "")).thenReturn("saved@test.com");
        assertEquals("saved@test.com", sessionManager.getSavedAccount());
    }

    @Test
    public void getSavedPassword_returnsStoredValue() {
        when(mockPrefs.getString(Constants.KEY_SAVED_PASSWORD, "")).thenReturn("savedpwd");
        assertEquals("savedpwd", sessionManager.getSavedPassword());
    }

    @Test
    public void isRememberPassword_defaultsToFalse() {
        when(mockPrefs.getBoolean(Constants.KEY_REMEMBER_PWD, false)).thenReturn(false);
        assertFalse(sessionManager.isRememberPassword());
    }

    @Test
    public void isRememberPassword_whenTrue_returnsTrue() {
        when(mockPrefs.getBoolean(Constants.KEY_REMEMBER_PWD, false)).thenReturn(true);
        assertTrue(sessionManager.isRememberPassword());
    }

    // ===================== Auto Login =====================

    @Test
    public void setAutoLogin_true_savesFlag() {
        sessionManager.setAutoLogin(true);
        verify(mockEditor).putBoolean(Constants.KEY_AUTO_LOGIN, true);
    }

    @Test
    public void setAutoLogin_false_savesFlag() {
        sessionManager.setAutoLogin(false);
        verify(mockEditor).putBoolean(Constants.KEY_AUTO_LOGIN, false);
    }

    @Test
    public void isAutoLogin_defaultsToFalse() {
        when(mockPrefs.getBoolean(Constants.KEY_AUTO_LOGIN, false)).thenReturn(false);
        assertFalse(sessionManager.isAutoLogin());
    }

    @Test
    public void isAutoLogin_whenTrue_returnsTrue() {
        when(mockPrefs.getBoolean(Constants.KEY_AUTO_LOGIN, false)).thenReturn(true);
        assertTrue(sessionManager.isAutoLogin());
    }

    // ===================== Orders Persistence =====================

    @Test
    public void saveOrdersJson_storesJsonString() {
        String json = "[{\"id\":\"ORD123\"}]";
        sessionManager.saveOrdersJson(json);
        verify(mockEditor).putString(Constants.KEY_ORDERS_JSON, json);
    }

    @Test
    public void getOrdersJson_whenNotSet_returnsEmptyArray() {
        when(mockPrefs.getString(Constants.KEY_ORDERS_JSON, "[]")).thenReturn("[]");
        assertEquals("[]", sessionManager.getOrdersJson());
    }

    @Test
    public void getOrdersJson_returnsStoredJson() {
        String json = "[{\"id\":\"ORD456\"}]";
        when(mockPrefs.getString(Constants.KEY_ORDERS_JSON, "[]")).thenReturn(json);
        assertEquals(json, sessionManager.getOrdersJson());
    }

    // ===================== Clear All =====================

    @Test
    public void clearAll_callsClearOnEditor() {
        sessionManager.clearAll();
        verify(mockEditor).clear();
        verify(mockEditor).apply();
    }
}
