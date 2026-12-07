extends Node3D

const PLAYER_SPEED := 6.0
const JUMP_VELOCITY := 8.0
const GRAVITY := 22.0
const WORLD_LIMIT := 43.0

var player: CharacterBody3D
var camera: Camera3D
var stick_vector := Vector2.ZERO
var walk_clock := 0.0
var leg_pivots: Array[Node3D] = []
var tail_pivot: Node3D
var collectibles: Array[Node3D] = []
var score := 0
var status_label: Label

class TouchStick:
	extends Control
	signal vector_changed(value: Vector2)
	var touch_id := -1
	var value := Vector2.ZERO
	var knob := Vector2.ZERO

	func _ready() -> void:
		custom_minimum_size = Vector2(154, 154)
		size = Vector2(154, 154)
		mouse_filter = Control.MOUSE_FILTER_STOP
		knob = custom_minimum_size * 0.5
		queue_redraw()

	func _gui_input(event: InputEvent) -> void:
		if event is InputEventScreenTouch:
			if event.pressed and touch_id == -1:
				touch_id = event.index
				_update_value(event.position)
			elif not event.pressed and event.index == touch_id:
				_release()
		elif event is InputEventScreenDrag and event.index == touch_id:
			_update_value(event.position)
		elif event is InputEventMouseButton and event.button_index == MOUSE_BUTTON_LEFT:
			if event.pressed:
				touch_id = 0
				_update_value(event.position)
			else:
				_release()
		elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_LEFT):
			_update_value(event.position)

	func _release() -> void:
		touch_id = -1
		value = Vector2.ZERO
		knob = size * 0.5
		vector_changed.emit(value)
		queue_redraw()

	func _update_value(point: Vector2) -> void:
		var center := size * 0.5
		var radius: float = minf(size.x, size.y) * 0.34
		var delta := point - center
		knob = center + delta.limit_length(radius)
		value = Vector2(delta.x / radius, delta.y / radius).limit_length(1.0)
		vector_changed.emit(value)
		queue_redraw()

	func _draw() -> void:
		var center := size * 0.5
		var radius: float = minf(size.x, size.y) * 0.46
		draw_circle(center, radius, Color(0.025, 0.07, 0.10, 0.48))
		draw_arc(center, radius, 0.0, TAU, 56, Color(0.78, 0.94, 1.0, 0.78), 3.0)
		draw_circle(knob, min(size.x, size.y) * 0.23, Color(0.28, 0.72, 0.94, 0.94))
		draw_arc(knob, 0.23 * min(size.x, size.y), 0.0, TAU, 40, Color(1, 1, 1, 0.65), 2.0)

func _ready() -> void:
	_setup_input()
	_build_world()
	_build_player()
	_build_camera()
	_build_hud()
	_spawn_crystals()

func _setup_input() -> void:
	var keys := {
		"ui_up": [KEY_W, KEY_UP],
		"ui_down": [KEY_S, KEY_DOWN],
		"ui_left": [KEY_A, KEY_LEFT],
		"ui_right": [KEY_D, KEY_RIGHT]
	}
	for action in keys:
		for keycode in keys[action]:
			var event := InputEventKey.new()
			event.physical_keycode = keycode
			if not InputMap.action_has_event(action, event):
				InputMap.action_add_event(action, event)

func _material(color: Color, metallic: float = 0.0) -> StandardMaterial3D:
	var material := StandardMaterial3D.new()
	material.albedo_color = color
	material.roughness = 0.76
	material.metallic = metallic
	return material

func _piece(parent: Node3D, mesh: Mesh, color: Color, pos: Vector3, scale_value: Vector3 = Vector3.ONE) -> MeshInstance3D:
	var instance := MeshInstance3D.new()
	instance.mesh = mesh
	instance.material_override = _material(color)
	instance.position = pos
	instance.scale = scale_value
	parent.add_child(instance)
	return instance

func _build_world() -> void:
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-48, -32, 0)
	sun.light_energy = 1.25
	sun.shadow_enabled = true
	add_child(sun)

	var world_env := WorldEnvironment.new()
	var environment := Environment.new()
	environment.background_mode = Environment.BG_SKY
	var sky := Sky.new()
	var sky_material := ProceduralSkyMaterial.new()
	sky_material.sky_top_color = Color(0.12, 0.34, 0.62)
	sky_material.sky_horizon_color = Color(0.62, 0.80, 0.91)
	sky_material.ground_bottom_color = Color(0.16, 0.22, 0.12)
	sky_material.ground_horizon_color = Color(0.48, 0.58, 0.36)
	sky.sky_material = sky_material
	environment.sky = sky
	environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	environment.ambient_light_color = Color(0.68, 0.78, 0.91)
	environment.ambient_light_energy = 0.72
	environment.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	world_env.environment = environment
	add_child(world_env)

	var ground := StaticBody3D.new()
	ground.name = "Ground"
	var floor_mesh := PlaneMesh.new()
	floor_mesh.size = Vector2(100, 100)
	_piece(ground, floor_mesh, Color(0.25, 0.48, 0.19), Vector3.ZERO)
	var floor_collision := CollisionShape3D.new()
	var floor_shape := BoxShape3D.new()
	floor_shape.size = Vector3(100, 0.4, 100)
	floor_collision.shape = floor_shape
	floor_collision.position.y = -0.2
	ground.add_child(floor_collision)
	add_child(ground)

	# A broad sandy trail gives the player a clear route through the forest.
	var trail_mesh := PlaneMesh.new()
	trail_mesh.size = Vector2(9, 86)
	var trail := _piece(self, trail_mesh, Color(0.62, 0.49, 0.29), Vector3(0, 0.018, -5))
	trail.rotation.y = 0.08

	for i in range(26):
		var tree := Node3D.new()
		var x := float((i * 17) % 76 - 38)
		var z := float((i * 23) % 78 - 39)
		if absf(x) < 7.0:
			x = signf(x + 0.1) * (10.0 + float(i % 4))
		tree.position = Vector3(x, 0, z)
		var trunk_mesh := CylinderMesh.new()
		trunk_mesh.top_radius = 0.20
		trunk_mesh.bottom_radius = 0.34
		trunk_mesh.height = 2.35
		_piece(tree, trunk_mesh, Color(0.30, 0.17, 0.09), Vector3(0, 1.17, 0))
		var crown_mesh := SphereMesh.new()
		crown_mesh.radius = 1.25
		crown_mesh.height = 2.45
		_piece(tree, crown_mesh, Color(0.10, 0.31 + float(i % 4) * 0.035, 0.13), Vector3(0, 2.7, 0), Vector3(1.0, 1.1, 1.0))
		add_child(tree)

	for i in range(22):
		var rock_mesh := SphereMesh.new()
		rock_mesh.radius = 0.45 + float(i % 3) * 0.18
		rock_mesh.height = 0.7 + float(i % 3) * 0.18
		var rock := _piece(self, rock_mesh, Color(0.34, 0.38, 0.39), Vector3(float((i * 11) % 68 - 34), 0.24, float((i * 7) % 70 - 35)))
		rock.rotation_degrees = Vector3(float(i * 13 % 25), float(i * 31), float(i * 17 % 20))

	for i in range(36):
		var tuft_mesh := SphereMesh.new()
		tuft_mesh.radius = 0.20
		tuft_mesh.height = 0.42
		var x := float((i * 19) % 82 - 41)
		var z := float((i * 29) % 82 - 41)
		var tuft := _piece(self, tuft_mesh, Color(0.18, 0.39 + float(i % 3) * 0.05, 0.12), Vector3(x, 0.18, z), Vector3(0.45, 1.0, 0.45))
		tuft.rotation_degrees.y = float(i * 37)

func _build_player() -> void:
	player = CharacterBody3D.new()
	player.name = "SorenaHeroDinosaur"
	player.position = Vector3(0, 0.12, 2.0)

	var body_mesh := CapsuleMesh.new()
	body_mesh.radius = 0.58
	body_mesh.height = 1.95
	_piece(player, body_mesh, Color(0.10, 0.58, 0.34), Vector3(0, 1.08, 0), Vector3(1.15, 1.0, 1.35))

	var belly_mesh := SphereMesh.new()
	belly_mesh.radius = 0.48
	belly_mesh.height = 0.9
	_piece(player, belly_mesh, Color(0.77, 0.78, 0.48), Vector3(0, 0.93, -0.25), Vector3(0.88, 0.9, 0.72))

	var head_mesh := SphereMesh.new()
	head_mesh.radius = 0.57
	head_mesh.height = 1.08
	_piece(player, head_mesh, Color(0.14, 0.70, 0.41), Vector3(0, 1.92, -0.78), Vector3(1.0, 0.95, 1.08))

	var snout_mesh := SphereMesh.new()
	snout_mesh.radius = 0.34
	snout_mesh.height = 0.43
	_piece(player, snout_mesh, Color(0.23, 0.78, 0.48), Vector3(0, 1.70, -1.25), Vector3(1.0, 0.72, 1.2))

	var nostril_mesh := SphereMesh.new()
	nostril_mesh.radius = 0.045
	nostril_mesh.height = 0.07
	_piece(player, nostril_mesh, Color(0.035, 0.12, 0.075), Vector3(-0.18, 1.82, -1.53))
	_piece(player, nostril_mesh, Color(0.035, 0.12, 0.075), Vector3(0.18, 1.82, -1.53))

	var eye_white := SphereMesh.new()
	eye_white.radius = 0.145
	eye_white.height = 0.23
	_piece(player, eye_white, Color(1.0, 0.96, 0.78), Vector3(-0.43, 2.04, -1.12))
	_piece(player, eye_white, Color(1.0, 0.96, 0.78), Vector3(0.43, 2.04, -1.12))
	var pupil := SphereMesh.new()
	pupil.radius = 0.075
	pupil.height = 0.13
	_piece(player, pupil, Color(0.025, 0.035, 0.025), Vector3(-0.47, 2.04, -1.235))
	_piece(player, pupil, Color(0.025, 0.035, 0.025), Vector3(0.39, 2.04, -1.235))

	# Back plates make the silhouette read as a friendly young dinosaur.
	for i in range(6):
		var spike_mesh := CylinderMesh.new()
		spike_mesh.bottom_radius = 0.19
		spike_mesh.top_radius = 0.015
		spike_mesh.height = 0.42 + float(i % 2) * 0.12
		var spike := _piece(player, spike_mesh, Color(0.93, 0.63, 0.20), Vector3(0, 1.78, 0.55 - float(i) * 0.27))
		spike.rotation.z = PI

	tail_pivot = Node3D.new()
	tail_pivot.position = Vector3(0, 1.0, 0.88)
	player.add_child(tail_pivot)
	var tail_mesh := SphereMesh.new()
	tail_mesh.radius = 0.40
	tail_mesh.height = 0.60
	_piece(tail_pivot, tail_mesh, Color(0.10, 0.55, 0.33), Vector3(0, 0, 0.55), Vector3(0.72, 0.7, 1.9))

	for side in [-1.0, 1.0]:
		var arm_mesh := CapsuleMesh.new()
		arm_mesh.radius = 0.14
		arm_mesh.height = 0.62
		var arm := _piece(player, arm_mesh, Color(0.12, 0.62, 0.37), Vector3(side * 0.60, 1.28, -0.42))
		arm.rotation.z = side * -0.45

		var leg_pivot := Node3D.new()
		leg_pivot.position = Vector3(side * 0.34, 0.52, 0.02)
		player.add_child(leg_pivot)
		var leg_mesh := CapsuleMesh.new()
		leg_mesh.radius = 0.19
		leg_mesh.height = 0.76
		_piece(leg_pivot, leg_mesh, Color(0.08, 0.43, 0.27), Vector3(0, -0.16, 0))
		var foot_mesh := SphereMesh.new()
		foot_mesh.radius = 0.24
		foot_mesh.height = 0.25
		_piece(leg_pivot, foot_mesh, Color(0.13, 0.53, 0.31), Vector3(0, -0.43, -0.12), Vector3(1.2, 0.7, 1.4))
		leg_pivots.append(leg_pivot)

	var collision := CollisionShape3D.new()
	var capsule := CapsuleShape3D.new()
	capsule.radius = 0.48
	capsule.height = 1.9
	collision.shape = capsule
	collision.position.y = 0.95
	player.add_child(collision)
	add_child(player)

func _build_camera() -> void:
	camera = Camera3D.new()
	camera.position = Vector3(0, 5.3, 10.5)
	camera.fov = 66.0
	camera.current = true
	add_child(camera)
	camera.look_at(player.global_position + Vector3(0, 1.0, 0), Vector3.UP)

func _build_hud() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var hud := Control.new()
	hud.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	layer.add_child(hud)

	status_label = Label.new()
	status_label.position = Vector2(22, 18)
	status_label.add_theme_font_size_override("font_size", 23)
	status_label.add_theme_color_override("font_color", Color.WHITE)
	status_label.add_theme_color_override("font_shadow_color", Color(0, 0, 0, 0.9))
	status_label.add_theme_constant_override("shadow_offset_x", 2)
	status_label.add_theme_constant_override("shadow_offset_y", 2)
	hud.add_child(status_label)

	var stick := TouchStick.new()
	stick.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	stick.position = Vector2(26, -180)
	stick.vector_changed.connect(func(value: Vector2) -> void: stick_vector = value)
	hud.add_child(stick)

	var jump_button := Button.new()
	jump_button.text = "پرش"
	jump_button.custom_minimum_size = Vector2(116, 82)
	jump_button.size = Vector2(116, 82)
	jump_button.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	jump_button.position = Vector2(-148, -124)
	jump_button.add_theme_font_size_override("font_size", 27)
	jump_button.add_theme_color_override("font_color", Color.WHITE)
	jump_button.add_theme_stylebox_override("normal", _button_style(Color(0.10, 0.46, 0.72, 0.92)))
	jump_button.add_theme_stylebox_override("pressed", _button_style(Color(0.06, 0.31, 0.52, 1.0)))
	jump_button.pressed.connect(_jump)
	hud.add_child(jump_button)

func _button_style(color: Color) -> StyleBoxFlat:
	var style := StyleBoxFlat.new()
	style.bg_color = color
	style.corner_radius_top_left = 22
	style.corner_radius_top_right = 22
	style.corner_radius_bottom_left = 22
	style.corner_radius_bottom_right = 22
	style.border_width_left = 2
	style.border_width_right = 2
	style.border_width_top = 2
	style.border_width_bottom = 2
	style.border_color = Color(0.82, 0.94, 1.0, 0.85)
	return style

func _spawn_crystals() -> void:
	for i in range(12):
		var crystal := Node3D.new()
		crystal.position = Vector3(float((i * 13) % 24 - 12), 0.9, float(-5 - i * 5))
		var gem_mesh := SphereMesh.new()
		gem_mesh.radius = 0.34
		gem_mesh.height = 0.72
		var gem := MeshInstance3D.new()
		gem.mesh = gem_mesh
		var gem_material := StandardMaterial3D.new()
		gem_material.albedo_color = Color(0.18, 0.86, 1.0)
		gem_material.emission_enabled = true
		gem_material.emission = Color(0.08, 0.52, 0.85)
		gem_material.metallic = 0.35
		gem.material_override = gem_material
		crystal.add_child(gem)
		var ring_mesh := TorusMesh.new()
		ring_mesh.inner_radius = 0.42
		ring_mesh.outer_radius = 0.48
		var ring := MeshInstance3D.new()
		ring.mesh = ring_mesh
		ring.material_override = gem_material
		ring.rotation.x = PI * 0.5
		crystal.add_child(ring)
		add_child(crystal)
		collectibles.append(crystal)

func _jump() -> void:
	if player and player.is_on_floor():
		player.velocity.y = JUMP_VELOCITY

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventKey and event.pressed and event.keycode == KEY_SPACE:
		_jump()

func _physics_process(delta: float) -> void:
	var input_vector := stick_vector
	input_vector.y = -input_vector.y
	input_vector += Input.get_vector("ui_left", "ui_right", "ui_up", "ui_down")
	input_vector = input_vector.limit_length(1.0)

	var forward := -camera.global_basis.z
	forward.y = 0.0
	forward = forward.normalized()
	var right := camera.global_basis.x
	right.y = 0.0
	right = right.normalized()
	var direction := (right * input_vector.x + forward * input_vector.y).normalized()

	if direction.length() > 0.08:
		player.velocity.x = direction.x * PLAYER_SPEED
		player.velocity.z = direction.z * PLAYER_SPEED
		player.rotation.y = lerp_angle(player.rotation.y, atan2(-direction.x, -direction.z), delta * 8.0)
	else:
		player.velocity.x = move_toward(player.velocity.x, 0.0, PLAYER_SPEED * 5.0 * delta)
		player.velocity.z = move_toward(player.velocity.z, 0.0, PLAYER_SPEED * 5.0 * delta)

	if not player.is_on_floor():
		player.velocity.y -= GRAVITY * delta
	player.move_and_slide()
	player.position.x = clampf(player.position.x, -WORLD_LIMIT, WORLD_LIMIT)
	player.position.z = clampf(player.position.z, -WORLD_LIMIT, WORLD_LIMIT)

	walk_clock += delta * (10.0 if direction.length() > 0.08 else 2.0)
	if leg_pivots.size() == 2:
		var swing := sin(walk_clock) * (0.52 if direction.length() > 0.08 else 0.035)
		leg_pivots[0].rotation.x = swing
		leg_pivots[1].rotation.x = -swing
	if tail_pivot:
		tail_pivot.rotation.x = sin(walk_clock * 0.55) * 0.12
		tail_pivot.rotation.y = sin(walk_clock * 0.35) * 0.16

	for crystal in collectibles.duplicate():
		if not is_instance_valid(crystal):
			collectibles.erase(crystal)
			continue
		crystal.rotation.y += delta * 1.7
		crystal.position.y = 0.9 + sin(Time.get_ticks_msec() * 0.002 + crystal.position.z) * 0.13
		if player.global_position.distance_to(crystal.global_position) < 1.45:
			score += 1
			collectibles.erase(crystal)
			crystal.queue_free()

	var camera_target := player.global_position + Vector3(0, 5.2, 10.0)
	camera.global_position = camera.global_position.lerp(camera_target, minf(delta * 4.2, 1.0))
	camera.look_at(player.global_position + Vector3(0, 1.0, 0), Vector3.UP)
	status_label.text = "ماجراجویی سورنا   |   کریستال‌ها: %d / 12" % score
