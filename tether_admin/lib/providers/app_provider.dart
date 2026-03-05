import 'dart:convert';
import 'package:flutter/material.dart';
import '../models/models.dart';
import '../services/api_service.dart';

class AppProvider with ChangeNotifier {
  final ApiService _apiService = ApiService();

  List<Project> _projects = [];
  bool _isLoading = false;
  Project? _selectedProject;

  List<Project> get projects => _projects;
  bool get isLoading => _isLoading;
  Project? get selectedProject => _selectedProject;

  Future<void> loadProjects() async {
    _isLoading = true;
    notifyListeners();
    try {
      _projects = await _apiService.getProjects();
    } catch (e) {
      print("Error loading projects: $e");
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> createProject(String name) async {
    await _apiService.createProject(name);
    await loadProjects();
  }

  void selectProject(Project project) {
    _selectedProject = project;
    notifyListeners();
  }

  Future<void> updateConfig(String key, String valueJson, String env) async {
    if (_selectedProject == null) return;
    try {
      Map<String, dynamic> valueMap = json.decode(valueJson);
      await _apiService.updateConfig(_selectedProject!.id, key, valueMap, env);
    } catch (e) {
      print("Error updating config: $e");
      rethrow;
    }
  }
}
