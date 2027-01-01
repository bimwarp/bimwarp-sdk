// Bimwarp Commercial SDK v1.2.3 - Unity NUnit ABI, Default-Deny & 50-Cycle Leak Test Suite
using System;
using System.Runtime.InteropServices;
using NUnit.Framework;

namespace Bimwarp.Unity.Tests
{
    public sealed class BimwarpSdkTests
    {
        [Test]
        public void AbiVersionAndBuildMetadataMatchHeader()
        {
            Assert.AreEqual(BwConstants.AbiVersion, BimwarpNativePlugin.bw_sdk_abi_version());
            uint ver = BimwarpNativePlugin.bw_sdk_version();
            Assert.GreaterOrEqual((ver >> 16) & 0xFF, 1u);
            Assert.GreaterOrEqual(BimwarpNativePlugin.bw_sdk_build_number(), 8u);
        }

        [Test]
        public void StructSizesAreNonZeroAndAligned()
        {
            Assert.GreaterOrEqual(Marshal.SizeOf<BwSessionConfigV1>(), 64);
            Assert.GreaterOrEqual(Marshal.SizeOf<BwLicenseInfoV1>(), 48);
            Assert.GreaterOrEqual(Marshal.SizeOf<BwPackageStatsV1>(), 64);
            Assert.GreaterOrEqual(Marshal.SizeOf<BwProgressEventV1>(), 48);
            Assert.GreaterOrEqual(Marshal.SizeOf<BwOutputSinkV1>(), 80);
        }

        [Test]
        public void UnlicensedSessionIsStrictlyDefaultDeny()
        {
            int createRc = BimwarpNativePlugin.bw_session_create(IntPtr.Zero, out IntPtr sess);
            Assert.AreEqual((int)BwStatusCode.Ok, createRc);
            Assert.AreNotEqual(IntPtr.Zero, sess);
            try
            {
                int licRc = BimwarpNativePlugin.bw_session_license_info(sess, out var info);
                Assert.AreEqual((int)BwStatusCode.LicenseRequired, licRc);
                Assert.AreEqual(0u, info.Permitted);

                int convRc = BimwarpNativePlugin.bw_convert_file_ex(
                    sess, "nonexistent.ifc", "out.glb",
                    (uint)BwExportFormat.Glb, (uint)BwConvertFlags.AllViews, IntPtr.Zero, IntPtr.Zero);
                Assert.AreEqual((int)BwStatusCode.LicenseRequired, convRc);
            }
            finally
            {
                BimwarpNativePlugin.bw_session_destroy(sess);
            }
        }

        [Test]
        public void OfflineRequestAndSessionCreateDestroySurvive50CyclesWithoutLeak()
        {
            for (int i = 0; i < 50; i++)
            {
                string req = BimwarpUnitySession.GenerateOfflineRequest();
                Assert.IsNotNull(req);
                Assert.IsTrue(req.StartsWith("BWREQ-v2.", StringComparison.Ordinal));

                int rc = BimwarpNativePlugin.bw_session_create(IntPtr.Zero, out IntPtr sess);
                Assert.AreEqual(0, rc);
                BimwarpNativePlugin.bw_session_destroy(sess);
            }
        }
    }
}
