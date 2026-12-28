package com.exemplo.bancada;

interface IPrivilegedService {
    void destroy();
    String runCommand(String command);
}
