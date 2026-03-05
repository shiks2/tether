import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/app_provider.dart';

class ConfigEditorScreen extends StatefulWidget {
  @override
  _ConfigEditorScreenState createState() => _ConfigEditorScreenState();
}

class _ConfigEditorScreenState extends State<ConfigEditorScreen> {
  final _keyController = TextEditingController();
  final _valueController = TextEditingController();
  String _env = "PROD";

  @override
  Widget build(BuildContext context) {
    final project = context.watch<AppProvider>().selectedProject;

    return Scaffold(
      appBar: AppBar(title: Text('Config: ${project?.name ?? ""}')),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          children: [
            DropdownButton<String>(
              value: _env,
              items: [
                "DEV",
                "PROD",
              ].map((e) => DropdownMenuItem(value: e, child: Text(e))).toList(),
              onChanged: (v) => setState(() => _env = v!),
            ),
            TextField(
              controller: _keyController,
              decoration: InputDecoration(
                labelText: "Config Key (e.g. boss_hp)",
              ),
            ),
            SizedBox(height: 10),
            TextField(
              controller: _valueController,
              decoration: InputDecoration(
                labelText: "JSON Value (e.g. {\"hp\": 500})",
              ),
              maxLines: 5,
            ),
            SizedBox(height: 20),
            ElevatedButton(
              onPressed: () async {
                try {
                  await context.read<AppProvider>().updateConfig(
                    _keyController.text,
                    _valueController.text,
                    _env,
                  );
                  ScaffoldMessenger.of(
                    context,
                  ).showSnackBar(SnackBar(content: Text("Saved!")));
                } catch (e) {
                  ScaffoldMessenger.of(
                    context,
                  ).showSnackBar(SnackBar(content: Text("Error: $e")));
                }
              },
              child: Text("Update Config"),
            ),
          ],
        ),
      ),
    );
  }
}
