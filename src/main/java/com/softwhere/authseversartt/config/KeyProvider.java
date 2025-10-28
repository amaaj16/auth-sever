package com.softwhere.authseversartt.config;

import java.util.Arrays;
import java.util.List;

public class KeyProvider {
	public static List<String> retrieveKeys(){
		return Arrays.asList("status", "contract", "pass", "password","key","auth","tok","token","jwt", "apiKey", "logueandose","LdapID");
	}
}