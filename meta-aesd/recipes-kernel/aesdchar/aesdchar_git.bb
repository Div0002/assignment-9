SUMMARY = "AESD character device driver"
DESCRIPTION = "Character driver with synchronized circular buffer"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "git://github.com/Div0002/assignment-4.git;protocol=https;branch=main;destsuffix=git"
SRC_URI += "file://aesdchar-start-stop"

SRCREV = "bd148676b4d36392396823f87f8bf3cc53c01c59"

S = "${UNPACKDIR}/git/aesd-char-driver"

inherit module update-rc.d

INITSCRIPT_NAME = "aesdchar"
INITSCRIPT_PARAMS = "start 98 2 3 4 5 . stop 02 0 1 6 ."

do_compile() {
    unset CFLAGS CPPFLAGS CXXFLAGS LDFLAGS

    oe_runmake -C ${STAGING_KERNEL_DIR} \
        O=${STAGING_KERNEL_BUILDDIR} \
        M=${S} \
        CC="${KERNEL_CC}" \
        LD="${KERNEL_LD}" \
        AR="${KERNEL_AR}" \
        OBJCOPY="${KERNEL_OBJCOPY}" \
        STRIP="${KERNEL_STRIP}" \
        KBUILD_EXTRA_SYMBOLS="${KBUILD_EXTRA_SYMBOLS}" \
        modules
}

do_install() {
    install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra

    install -m 0644 ${S}/aesdchar.ko \
        ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/aesdchar.ko

    install -d ${D}${bindir}

    install -m 0755 ${S}/aesdchar_load \
        ${D}${bindir}/aesdchar_load

    install -m 0755 ${S}/aesdchar_unload \
        ${D}${bindir}/aesdchar_unload

    install -d ${D}${sysconfdir}/init.d

    install -m 0755 ${UNPACKDIR}/aesdchar-start-stop \
        ${D}${sysconfdir}/init.d/aesdchar
}

FILES:${PN} += " \
    ${sysconfdir}/init.d/aesdchar \
    ${bindir}/aesdchar_load \
    ${bindir}/aesdchar_unload \
"

RDEPENDS:${PN} += "kernel-module-aesdchar"
