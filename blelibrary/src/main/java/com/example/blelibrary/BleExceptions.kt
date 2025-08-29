package com.example.blelibrary

class BleScannerNotAvailable(message: String) : Exception(message)
class BleNotSupportedException(message: String) : Exception(message)

class BleNotEnabledException(message: String) : Exception(message)

class BleMissingPermissionsException(message: String) : Exception(message)

class BleDeviceNotFoundException(message: String) : Exception(message)

class BleConnectToDeviceFailedException(message: String) : Exception(message)

class BleNotConnectedException(message: String) : Exception(message)

class BleServiceNotFoundException(message: String) : Exception(message)

class BleCharacteristicNotFoundException(message: String) : Exception(message)

class BleCharacteristicReadNotSupportedException(message: String) : Exception(message)

class BleCharacteristicReadFailedException(message: String) : Exception(message)