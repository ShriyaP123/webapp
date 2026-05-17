
package edu.northeastern.cloudnativeapp.service;

public enum VerifyResult {
    SUCCESS,
    TOKEN_NOT_FOUND,
    WRONG_EMAIL,
    ALREADY_USED,
    EXPIRED
}