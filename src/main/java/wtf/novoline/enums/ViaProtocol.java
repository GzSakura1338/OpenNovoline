package wtf.novoline.enums;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;

public enum ViaProtocol {
   R1_18(ProtocolVersion.v1_18, ViaReleases.V1_18),
   R1_17_1(ProtocolVersion.v1_17_1, ViaReleases.V1_17_1),
   R1_17(ProtocolVersion.v1_17, ViaReleases.V1_17),
   R1_16_4(ProtocolVersion.v1_16_4, ViaReleases.V1_16_4),
   R1_16_3(ProtocolVersion.v1_16_3, ViaReleases.V1_16_3),
   R1_16_2(ProtocolVersion.v1_16_2, ViaReleases.V1_16_2),
   R1_16_1(ProtocolVersion.v1_16_1, ViaReleases.V1_16_1),
   R1_16(ProtocolVersion.v1_16, ViaReleases.V1_16),
   R1_15_2(ProtocolVersion.v1_15_2, ViaReleases.V1_15_2),
   R1_15_1(ProtocolVersion.v1_15_1, ViaReleases.V1_15_1),
   R1_15(ProtocolVersion.v1_15, ViaReleases.V1_15),
   R1_14_4(ProtocolVersion.v1_14_4, ViaReleases.V1_14_4),
   R1_14_3(ProtocolVersion.v1_14_3, ViaReleases.V1_14_3),
   R1_14_2(ProtocolVersion.v1_14_2, ViaReleases.V1_14_2),
   R1_14_1(ProtocolVersion.v1_14_1, ViaReleases.V1_14_1),
   R1_14(ProtocolVersion.v1_14, ViaReleases.V1_14),
   R1_13_2(ProtocolVersion.v1_13_2, ViaReleases.V1_13_2),
   R1_13_1(ProtocolVersion.v1_13_1, ViaReleases.V1_13_1),
   R1_13(ProtocolVersion.v1_13, ViaReleases.V1_13),
   R1_12_2(ProtocolVersion.v1_12_2, ViaReleases.V1_12_2),
   R1_12_1(ProtocolVersion.v1_12_1, ViaReleases.V1_12_1),
   R1_12(ProtocolVersion.v1_12, ViaReleases.V1_12),
   R1_11_1(ProtocolVersion.v1_11_1, ViaReleases.V1_11_1),
   R1_11(ProtocolVersion.v1_11, ViaReleases.V1_11),
   R1_10(ProtocolVersion.v1_10, ViaReleases.V1_10),
   R1_9_3(ProtocolVersion.v1_9_3, ViaReleases.V1_9_3),
   R1_9_2(ProtocolVersion.v1_9_2, ViaReleases.V1_9_2),
   R1_9_1(ProtocolVersion.v1_9_1, ViaReleases.V1_9_1),
   R1_9(ProtocolVersion.v1_9, ViaReleases.V1_9),
   R1_8(ProtocolVersion.v1_8, ViaReleases.V1_8),
   R1_7_6(ProtocolVersion.v1_7_6, ViaReleases.V1_7_6),
   R1_7(ProtocolVersion.v1_7_1, ViaReleases.V1_7_1);

   private final ViaRelease viaRelease;
   private final ProtocolVersion protocolVersion;

   public static ViaProtocol createViaProtocol(int n) {
      for (ViaProtocol viaProtocol : values()) {
         if (viaProtocol.getProtocolVersion().getVersion() == n) {
            return viaProtocol;
         }
      }

      return null;
   }

   public static ProtocolVersion createProtocolVersion(int n) {
      for (ViaProtocol viaProtocol : values()) {
         if (viaProtocol.getProtocolVersion().getVersion() == n) {
            return viaProtocol.getProtocolVersion();
         }
      }

      return null;
   }

   public ViaRelease getViaRelease() {
      return this.viaRelease;
   }

   public static ViaRelease createViaRelease(int n) {
      for (ViaProtocol viaProtocol : values()) {
         if (viaProtocol.getProtocolVersion().getVersion() == n) {
            return viaProtocol.getViaRelease();
         }
      }

      return null;
   }

   private ViaProtocol(ProtocolVersion protocolVersion, ViaRelease viaRelease) {
      this.protocolVersion = protocolVersion;
      this.viaRelease = viaRelease;
   }

   public ProtocolVersion getProtocolVersion() {
      return this.protocolVersion;
   }
}
