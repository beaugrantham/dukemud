package com.dukemud.type;

/**
 * An enum that replaces a group of integer constants from the C headers.
 * value() is the number CircleMUD uses for it (in files and on the wire); cName() is the
 * name of the original C #define.
 */
public interface CEnum {
	int value();

	String cName();
}
