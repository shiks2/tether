import 'dart:convert';
import 'package:http/http.dart' as http;
import '../models/models.dart';

class ApiService {
  final String baseUrl = "http://localhost:8080/api/admin";

  // Projects
  Future<List<Project>> getProjects() async {
    final response = await http.get(Uri.parse('$baseUrl/projects'));
    if (response.statusCode == 200) {
      final data = json.decode(response.body)['data'] as List;
      return data.map((json) => Project.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load projects');
    }
  }

  Future<Project> createProject(String name) async {
    final response = await http.post(
      Uri.parse('$baseUrl/projects'),
      headers: {'Content-Type': 'application/json'},
      body: json.encode({'name': name}),
    );
    if (response.statusCode == 200) {
      final data = json.decode(response.body)['data'];
      return Project.fromJson(data);
    } else {
      throw Exception('Failed to create project');
    }
  }

  // Configs
  Future<void> updateConfig(String projectId, String key, Map<String, dynamic> value, String env) async {
    final response = await http.post(
      Uri.parse('$baseUrl/config?projectId=$projectId'),
      headers: {'Content-Type': 'application/json'},
      body: json.encode({
        'key': key,
        'value': value,
        'environment': env,
      }),
    );
    if (response.statusCode != 200) {
      throw Exception('Failed to update config: ${response.body}');
    }
  }
}
