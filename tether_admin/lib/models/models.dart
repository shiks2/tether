// lib/models/project.dart
class Project {
  final String id;
  final String name;
  final String apiKey;

  Project({required this.id, required this.name, required this.apiKey});

  factory Project.fromJson(Map<String, dynamic> json) {
    return Project(
      id: json['id'],
      name: json['name'],
      apiKey: json['apiKey'],
    );
  }
}

// lib/models/game_config.dart
class GameConfig {
  final String id;
  final String key;
  final Map<String, dynamic> value;
  final String environment;

  GameConfig({
    required this.id,
    required this.key,
    required this.value,
    required this.environment,
  });

  factory GameConfig.fromJson(Map<String, dynamic> json) {
    return GameConfig(
      id: json['id'],
      key: json['key'],
      value: json['value'] as Map<String, dynamic>,
      environment: json['environment'],
    );
  }
}
