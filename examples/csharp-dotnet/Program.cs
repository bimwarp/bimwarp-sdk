using System;
using Bimwarp.Sdk;

if (args.Length < 2)
{
    Console.WriteLine("Usage: dotnet run -- <input.rvt|nwd|ifc|dwg> <output.glb>");
    return;
}

Console.WriteLine($"Bimwarp ABI v{NativeMethods.bw_sdk_abi_version()} | Hardware Request: {BimwarpSession.GenerateOfflineRequest()[..32]}...");

using var session = new BimwarpSession();
session.ConvertFile(args[0], args[1], ExportFormat.Glb);
Console.WriteLine($"Converted {args[0]} -> {args[1]}");
