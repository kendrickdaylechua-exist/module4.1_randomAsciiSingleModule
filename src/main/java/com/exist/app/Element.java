package com.exist.app;

class Element {
	private String key;
	private String value;

	public Element(String key, String value) {
		this.key = key;
		this.value = value;
	}

	public Element(String key) {
		this.key = key;
		this.value = "";
	}

	public String getKey() {
		return this.key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}