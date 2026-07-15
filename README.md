# meta-whisper

A Yocto / OpenEmbedded layer that puts the `whisper` CLI on any embedded-Linux
image. The device gets a real, routable, publicly verifiable IPv6 `/128` identity
on the Whisper network (AS219419, `2a04:2a01::/32`): keyless DANE / DNSSEC / RDAP
verification with no account, and the full control plane plus `/128` egress with
an API key.

```bitbake
IMAGE_INSTALL:append = " whisper"
```

That is the whole integration. `whisper` is a single, statically linked binary with
no runtime dependencies, so there is nothing to compile and nothing to configure.

## Add the layer

```sh
git clone https://github.com/whisper-sec/meta-whisper.git
bitbake-layers add-layer ../meta-whisper
```

Then add `whisper` to your image (the line above) and build as usual.

## On the device

```sh
# Keyless: prove any Whisper identity, no account, no key (Postel tier one).
whisper verify <address|fqdn>

# With a key: give this device its own routable /128 and route egress through it.
export WHISPER_API_KEY=whisper_live_xxx
whisper connect                 # WireGuard, or a no-root userspace SOCKS5 tunnel
whisper ip                      # proves traffic now sources from the device /128
```

## Same layer, from a Raspberry Pi to a SoC-FPGA

A hard-core SoC-FPGA that boots mainline Linux installs the exact same package as a
Raspberry Pi. This layer is reused as-is by:

- **AMD Zynq / Zynq UltraScale+** (Xilinx PetaLinux, which is Yocto underneath),
- **Microchip PolarFire SoC** BSPs,

and any Poky/OpenEmbedded distro. Add the layer, add `whisper` to `IMAGE_INSTALL`.

## What this recipe does

`recipes-support/whisper/whisper_0.131.0.bb` fetches the signed release binary,
verifies its SHA-256, and installs it to `/usr/bin/whisper`. It does not build
from source: the released asset is already `CGO_ENABLED=0` fully static with **no
libc dependency**, so it is the fully static artifact a from-source musl build
would have produced, and it runs identically on a glibc or a musl rootfs.

## Architectures

Offered on the arches the CLI publishes a Linux binary for today: **aarch64**
(`arm64`) and **x86-64** (`amd64`), covering Raspberry Pi, Zynq UltraScale+, and
64-bit boards. On any other arch the recipe fails fast with a clear message rather
than a cryptic one. More arches (32-bit ARM, RISC-V, MIPS) are enabled here as they
are published upstream at <https://github.com/whisper-sec/whisper-cli>.

## Yocto releases

Tested against `kirkstone`, `nanbield`, `scarthgap`, `styhead`, `walnascar`, and
`whinlatter` (see `LAYERSERIES_COMPAT_whisper` in `conf/layer.conf`).

## Layout

```
meta-whisper/
├── conf/layer.conf
└── recipes-support/whisper/whisper_0.131.0.bb
```

## Links

- Whisper for embedded systems: <https://embed.whisper.online>
- The CLI (MIT, source): <https://github.com/whisper-sec/whisper-cli>

## License

MIT. See [LICENSE](LICENSE).
