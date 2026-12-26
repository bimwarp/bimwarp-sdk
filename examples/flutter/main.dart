import 'package:flutter/material.dart';
import 'package:bimwarp_flutter/bimwarp_flutter.dart';

void main() => runApp(const BimwarpFlutterDemoApp());

class BimwarpFlutterDemoApp extends StatefulWidget {
  const BimwarpFlutterDemoApp({super.key});

  @override
  State<BimwarpFlutterDemoApp> createState() => _BimwarpFlutterDemoAppState();
}

class _BimwarpFlutterDemoAppState extends State<BimwarpFlutterDemoApp> {
  final _sdk = BimwarpFlutterSdk();
  String _status = 'Ready: tap Convert to parse BIM natively via Dart FFI';

  void _runSample() {
    final abi = _sdk.abiVersion();
    final hwReq = _sdk.generateOfflineRequest();
    setState(() {
      _status = 'Bimwarp C-ABI v$abi initialized\nOffline token: ${hwReq.substring(0, 32)}...';
    });
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('Bimwarp Flutter FFI Sample')),
        body: Center(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(_status, textAlign: TextAlign.center),
                const SizedBox(height: 16),
                FilledButton(onPressed: _runSample, child: const Text('Verify Native SDK')),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
