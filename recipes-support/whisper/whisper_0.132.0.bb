SUMMARY = "Whisper CLI: a routable IPv6 /128 identity and safe egress for any device"
DESCRIPTION = "The official Whisper command-line tool. Gives an embedded Linux device a \
real, routable, publicly verifiable IPv6 /128 identity on the Whisper network \
(AS219419, 2a04:2a01::/32): keyless DANE/DNSSEC/RDAP verification with no account, \
and the full control plane plus /128 egress (WireGuard or a no-root userspace SOCKS5 \
tunnel) with an API key. Reused as-is by AMD Zynq / Zynq UltraScale+ (PetaLinux) and \
Microchip PolarFire SoC BSPs. A hard-core SoC-FPGA that boots mainline Linux installs \
the same package as a Raspberry Pi."
HOMEPAGE = "https://whisper.online"
BUGTRACKER = "https://github.com/whisper-sec/whisper-cli/issues"
SECTION = "console/network"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

# ---------------------------------------------------------------------------
# Prebuilt, fully static (CGO-free) Go binary. There is nothing to compile: the
# released asset is `statically linked` with no libc dependency at all, so it runs
# identically on a glibc or a musl rootfs. This is the "fully static" artifact a
# from-source musl build would have produced, without any toolchain on the host.
# (bin_package / prebuilt-static style: fetch the signed release asset, install it.)
# ---------------------------------------------------------------------------

# Map the Yocto target arch to the released GOARCH asset name. Extend this list as
# whisper-cli publishes more Linux arches (see platforms.txt in whisper-sec/whisper-cli).
WHISPER_GOARCH:x86-64  = "amd64"
WHISPER_GOARCH:aarch64 = "arm64"

# A clear, helpful failure (never an opaque one) on an arch we do not yet ship a
# binary for. Today: x86-64 and aarch64 (covers Raspberry Pi, Zynq UltraScale+,
# and 64-bit OpenWrt/PolarFire-class targets).
python () {
    if not d.getVar('WHISPER_GOARCH'):
        arch = d.getVar('TARGET_ARCH')
        bb.fatal("meta-whisper: no prebuilt `whisper` binary for TARGET_ARCH='%s' yet. "
                 "Published Linux arches: x86-64 (amd64), aarch64 (arm64). "
                 "Track/request more at https://github.com/whisper-sec/whisper-cli "
                 "(platforms.txt)." % arch)
}

# The download is a bare binary (no archive extension), saved as `whisper`. bitbake
# recognises it is not an archive and simply copies it into the unpack dir.
SRC_URI = "https://github.com/whisper-sec/whisper-cli/releases/download/v${PV}/whisper-linux-${WHISPER_GOARCH};downloadfilename=whisper;name=${WHISPER_GOARCH}"

# Per-arch checksums for v${PV} (from the release checksums.txt, PGP-signed upstream).
SRC_URI[arm64.sha256sum] = "9788dad6d906871f163cb51fbfdd1f6fcd7907de50ba358d9fe4b09b7f6f617a"
SRC_URI[amd64.sha256sum] = "d9e356c42efc17e22b4cfdefbae428957ffd80df7f7b46deba4e0ec56d1d7b8b"

# The unpacked binary lands in WORKDIR on kirkstone-era releases and in UNPACKDIR on
# scarthgap+; default UNPACKDIR to WORKDIR so do_install finds it on either.
UNPACKDIR ?= "${WORKDIR}"
S = "${WORKDIR}"

# Only ship binaries for arches we actually have.
COMPATIBLE_HOST = "(x86_64|aarch64).*-linux"

# It is a foreign, already-stripped, statically linked binary: skip the strip/QA
# steps that assume a locally compiled, dynamically linked ELF.
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_SYSROOT_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
INSANE_SKIP:${PN} += "already-stripped ldflags"

# Statically linked: no runtime library dependencies.
RDEPENDS:${PN} = ""

do_install () {
    install -d ${D}${bindir}
    install -m 0755 ${UNPACKDIR}/whisper ${D}${bindir}/whisper
}

FILES:${PN} = "${bindir}/whisper"
