package io.github.ppzxc.boilerplate.architecture;

/// The packages of each layer. The first `..` leaves room for a bounded context.
final class Layers {

    static final String ROOT = "io.github.ppzxc.boilerplate";
    static final String DOMAIN = ROOT + "..domain..";
    static final String APPLICATION = ROOT + "..application..";
    static final String INPUT_PORT = ROOT + "..application.port.input..";
    static final String OUTPUT_PORT = ROOT + "..application.port.output..";
    static final String SERVICE = ROOT + "..application.service..";
    static final String AUTOCONFIGURE = ROOT + "..application.autoconfigure..";
    static final String INPUT_ADAPTER = ROOT + "..adapter.input..";
    static final String OUTPUT_ADAPTER = ROOT + "..adapter.output..";

    private Layers() {}
}
