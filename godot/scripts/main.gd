extends Node3D

const PLAYER_SPEED := 6.2
const JUMP_VELOCITY := 8.0
const GRAVITY := 22.0

var player: CharacterBody3D
var camera: Camera3D
var dinosaur_parts: Array[Node3D] = []
var stick_vector := Vector2.ZERO
var walk_clock := 0.0
var jump_button: Button
var status_label: Label

class TouchStick:
	extends Control
	signal vector_changed(value: Vector2)
	var touch_id := -1
	var value := Vector2.ZERO
	var knob := Vector2.ZERO
	func _ready() -> void:
		custom_minimum_size = Vector2(150, 150)
		mouse_filter = Control.MOUSE_FILTER_STOP
		queue_redraw()
	func _gui_input(event: InputEvent) -> void:
		if event is InputEventScreenTouch:
			if event.pressed and touch_id == -1:
				touch_id = event.index
				_update_value(event.position)
			elif not event.pressed and event.index == touch_id:
				touch_id = -1
				value = Vector2.ZERO
				knob = size * 0.5
				vector_changed.emit(value)
				queue_redraw()
		elif event is InputEventScreenDrag and event.index == touch_id:
			_update_value(event.position)
		elif event is InputEventMouseButton and event.button_index == MOUSE_BUTTON_LEFT:
			if event.pressed:
				touch_id = 0
				_update_value(event.position)
			else:
				touch_id = -1
				value = Vector2.ZERO
				knob = size * 0.5
				vector_changed.emit(value)
				queue_redraw()
		elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_LEFT):
			_update_value(event.position)
	func _update_value(point: Vector2) -> void:
		var center := size * 0.5
		var delta := point - center
		var radius := min(size.x, size.y) * 0.34
		knob = center + delta.limit_length(radius)
		value = Vector2(delta.x / radius, delta.y / radius).limit_length(1.0)
		vector_changed.emit(value)
		queue_redraw()
	func _draw() -> void:
		var center := size * 0.5
		draw_circle(center, min(size.x, size.y) * 0.46, Color(0.05, 0.10, 0.15, 0.42))
		draw_arc(center, min(size.x, size.y) * 0.46, 0, TAU, 48, Color(0.8, 0.94, 1, 0.7), 3.0)
		draw_circle(knob if knob != Vector2.ZERO else center, min(size.x, size.y) * 0.23, Color(0.35, 0.78, 0.96, 0.88))

func _ready() -> void:
	_build_world()
	_build_player()
	_build_camera()
	_build_hud()

func _build_world() -> void:
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-52, -28, 0)
	sun.light_energy = 1.15
	add_child(sun)
	var env := WorldEnvironment.new()
	var environment := Environment.new()
	environment.background_mode = Environment.BG_SKY
	environment.sky = Sky.new()
	environment.sky.sky_material = ProceduralSkyMaterial.new()
	environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	environment.ambient_light_color = Color(0.68, 0.78, 0.91)
	environment.ambient_light_energy = 0.7
	env.environment = environment
	add_child(env)
	var ground := StaticBody3D.new()
	ground.name = "Ground"
	var mesh := MeshInstance3D.new()
	var plane := PlaneMesh.new()
	plane.size = Vector2(100, 100)
	mesh.mesh = plane
	var grass := StandardMaterial3D.new()
	grass.albedo_color = Color(0.24, 0.48, 0.19)
	grass.roughness = 1.0
	mesh.material_override = grass
	ground.add_child(mesh)
	var collision := CollisionShape3D.new()
	var shape := BoxShape3D.new()
	shape.size = Vector3(100, 0.4, 100)
	collision.shape = shape
	collision.position.y = -0.2
	ground.add_child(collision)
	add_child(ground)
	for i in range(18):
		var tree := Node3D.new()
		var x := float((i * 13) % 70 - 35)
		var z := float((i * 19) % 70 - 35)
		if Vector2(x, z).length() < 9.0:
			x += 15.0
		tree.position = Vector3(x, 0, z)
		var trunk := MeshInstance3D.new()
		var trunk_mesh := CylinderMesh.new()
		trunk_mesh.top_radius = 0.22
		trunk_mesh.bottom_radius = 0.34
		trunk_mesh.height = 2.2
		trunk.mesh = trunk_mesh
		var bark := StandardMaterial3D.new()
		bark.albedo_color = Color(0.31, 0.18, 0.1)
		trunk.material_override = bark
		trunk.position.y = 1.1
		tree.add_child(trunk)
		var crown := MeshInstance3D.new()
		var crown_mesh := SphereMesh.new()
		crown_mesh.radius = 1.25
		crown_mesh.height = 2.3
		crown.mesh = crown_mesh
		var leaves := StandardMaterial3D.new()
		leaves.albedo_color = Color(0.12, 0.34 + float(i % 3) * 0.04, 0.13)
		crown.material_override = leaves
		crown.position.y = 2.55
		tree.add_child(crown)
		add_child(tree)
	for i in range(10):
		var rock := MeshInstance3D.new()
		var rock_mesh := SphereMesh.new()
		rock_mesh.radius = 0.55 + float(i % 3) * 0.16
		rock_mesh.height = 0.8 + float(i % 3) * 0.2
		rock.mesh = rock_mesh
		var stone := StandardMaterial3D.new()
		stone.albedo_color = Color(0.34, 0.37, 0.38)
		rock.material_override = stone
		rock.position = Vector3(float(i * 7 - 32), 0.3, float((i * 11) % 28 - 14))
		add_child(rock)

func _make_dino_piece(parent: Node3D, mesh: Mesh, color: Color, pos: Vector3) -> MeshInstance3D:
	var piece := MeshInstance3D.new()
	piece.mesh = mesh
	var material := StandardMaterial3D.new()
	material.albedo_color = color
	material.roughness = 0.78
	piece.material_override = material
	piece.position = pos
	parent.add_child(piece)
	return piece

func _build_player() -> void:
	player = CharacterBody3D.new()
	player.name = "SorenaDinosaur"
	player.position = Vector3(0, 0.15, 0)
	var body_mesh := CapsuleMesh.new()
	body_mesh.radius = 0.62
	body_mesh.height = 1.9
	_make_dino_piece(player, body_mesh, Color(0.13, 0.66, 0.43), Vector3(0, 1.05, 0))
	var head_mesh := SphereMesh.new()
	head_mesh.radius = 0.58
	head_mesh.height = 1.0
	var head := _make_dino_piece(player, head_mesh, Color(0.18, 0.76, 0.48), Vector3(0, 1.9, -0.72))
	var snout_mesh := SphereMesh.new()
	snout_mesh.radius = 0.32
	snout_mesh.height = 0.42
	_make_dino_piece(player, snout_mesh, Color(0.25, 0.82, 0.52), Vector3(0, 1.72, -1.18))
	var eye_mesh := SphereMesh.new()
	eye_mesh.radius = 0.09
	eye_mesh.height = 0.18
	_make_dino_piece(player, eye_mesh, Color(0.03, 0.04, 0.04), Vector3(-0.43, 2.02, -0.98))
	_make_dino_piece(player, eye_mesh, Color(0.03, 0.04, 0.04), Vector3(0.43, 2.02, -0.98))
	var tail_mesh := CylinderMesh.new()
	tail_mesh.top_radius = 0.04
	tail_mesh.bottom_radius = 0.34
	tail_mesh.height = 1.55
	var tail := _make_dino_piece(player, tail_mesh, Color(0.1, 0.57, 0.36), Vector3(0, 0.95, 0.92))
	tail.rotation.x = PI * 0.5
	dinosaur_parts.append(tail)
	for side in [-1.0, 1.0]:
		var leg_mesh := CapsuleMesh.new()
		leg_mesh.radius = 0.18
		leg_mesh.height = 0.82
		var leg := _make_dino_piece(player, leg_mesh, Color(0.09, 0.48, 0.32), Vector3(side * 0.34, 0.42, 0.02))
		dinosaur_parts.append(leg)
	var collision := CollisionShape3D.new()
	var capsule := CapsuleShape3D.new()
	capsule.radius = 0.48
	capsule.height = 1.8
	collision.shape = capsule
	collision.position.y = 0.95
	player.add_child(collision)
	add_child(player)

func _build_camera() -> void:
	camera = Camera3D.new()
	camera.position = Vector3(0, 5.2, 9.5)
	camera.rotation_degrees = Vector3(-19, 0, 0)
	camera.current = true
	add_child(camera)

func _build_hud() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var hud := Control.new()
	hud.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	layer.add_child(hud)
	status_label = Label.new()
	status_label.text = "ماجراجویی سورنا  |  دایناسور را حرکت بده!"
	status_label.position = Vector2(22, 18)
	status_label.add_theme_font_size_override("font_size", 23)
	status_label.add_theme_color_override("font_color", Color.WHITE)
	status_label.add_theme_color_override("font_shadow_color", Color(0, 0, 0, 0.8))
	status_label.add_theme_constant_override("shadow_offset_x", 2)
	status_label.add_theme_constant_override("shadow_offset_y", 2)
	hud.add_child(status_label)
	var stick := TouchStick.new()
	stick.position = Vector2(28, -176)
	stick.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	stick.vector_changed.connect(func(v: Vector2): stick_vector = v)
	hud.add_child(stick)
	jump_button = Button.new()
	jump_button.text = "پرش"
	jump_button.custom_minimum_size = Vector2(112, 78)
	jump_button.position = Vector2(-145, -118)
	jump_button.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	jump_button.add_theme_font_size_override("font_size", 26)
	jump_button.pressed.connect(_jump)
	hud.add_child(jump_button)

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
	forward.y = 0
	forward = forward.normalized()
	var right := camera.global_basis.x
	right.y = 0
	right = right.normalized()
	var direction := (right * input_vector.x + forward * input_vector.y).normalized()
	if direction.length() > 0.08:
		player.velocity.x = direction.x * PLAYER_SPEED
		player.velocity.z = direction.z * PLAYER_SPEED
		player.rotation.y = lerp_angle(player.rotation.y, atan2(-direction.x, -direction.z), delta * 9.0)
	else:
		player.velocity.x = move_toward(player.velocity.x, 0.0, PLAYER_SPEED * 5.0 * delta)
		player.velocity.z = move_toward(player.velocity.z, 0.0, PLAYER_SPEED * 5.0 * delta)
	if not player.is_on_floor():
		player.velocity.y -= GRAVITY * delta
	player.move_and_slide()
	walk_clock += delta * (9.0 if direction.length() > 0.08 else 2.0)
	if dinosaur_parts.size() == 3:
		dinosaur_parts[0].rotation.x = PI * 0.5 + sin(walk_clock) * 0.12
		dinosaur_parts[1].rotation.x = sin(walk_clock) * 0.48
		dinosaur_parts[2].rotation.x = -sin(walk_clock) * 0.48
	var target := player.global_position + Vector3(0, 5.1, 9.2)
	camera.global_position = camera.global_position.lerp(target, delta * 4.0)
	camera.look_at(player.global_position + Vector3(0, 1.0, 0), Vector3.UP)
	status_label.text = "سورنا قهرمان ماجراجویی!  |  حرکت: جوی‌استیک  •  پرش: دکمه"
