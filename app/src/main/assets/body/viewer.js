// Dependency-free WebGL viewer for body.bin (see tools/build_body_model.py).
// Drag rotates, pinch zooms and moves, tap selects. The app calls window.jim.
(() => {
  "use strict";
  const canvas = document.querySelector("canvas");
  const status = document.querySelector("#status");
  // Say on screen what went wrong, so a failure on a phone can be reported.
  const fail = (reason) => {
    status.hidden = false;
    status.textContent = `The body model could not be shown: ${reason}`;
  };
  window.addEventListener("error", (e) => fail(e.message));
  const gl = canvas.getContext("webgl", { antialias: true });
  if (!gl) { status.textContent = "3D is not supported on this device."; return; }

  const vertexShader = `
    attribute vec3 position, normal;
    uniform mat3 rotation; uniform vec2 scale, pan;
    varying vec3 n;
    void main() {
      vec3 p = rotation * position;
      n = rotation * normal;
      gl_Position = vec4((p.xy + pan) * scale, -p.z * 0.5, 1.0);
    }`;
  const fragmentShader = `
    precision mediump float;
    uniform vec4 color; uniform float flatColor;
    varying vec3 n;
    void main() {
      vec3 u = normalize(n);
      float light = 0.38 + 0.62 * max(dot(u, normalize(vec3(0.35, 0.45, 0.82))), 0.0)
                  + 0.12 * max(dot(u, vec3(-0.8, 0.1, -0.5)), 0.0);
      gl_FragColor = vec4(color.rgb * mix(light, 1.0, flatColor), color.a);
    }`;

  function shader(type, source) {
    const s = gl.createShader(type);
    gl.shaderSource(s, source);
    gl.compileShader(s);
    return s;
  }
  const program = gl.createProgram();
  gl.attachShader(program, shader(gl.VERTEX_SHADER, vertexShader));
  gl.attachShader(program, shader(gl.FRAGMENT_SHADER, fragmentShader));
  gl.linkProgram(program);
  if (!gl.getProgramParameter(program, gl.LINK_STATUS)) { fail("the 3D shader did not start."); return; }
  gl.useProgram(program);
  const attribute = (name) => gl.getAttribLocation(program, name);
  const uniform = (name) => gl.getUniformLocation(program, name);
  const at = { position: attribute("position"), normal: attribute("normal") };
  const un = {};
  for (const name of ["rotation", "scale", "pan", "color", "flatColor"]) un[name] = uniform(name);
  gl.enableVertexAttribArray(at.position);
  gl.enableVertexAttribArray(at.normal);

  const view = { yaw: 0, pitch: 0, zoom: 1, x: 0, y: 0 };
  const colors = { background: [0.035, 0.043, 0.039], accent: [0.78, 0.95, 0.42] };
  let parts = [], keys = [], selected = "", queued = false;

  const host = (key) => window.Android && window.Android.onPick(key);

  function buffer(target, data) {
    const b = gl.createBuffer();
    gl.bindBuffer(target, b);
    gl.bufferData(target, data, gl.STATIC_DRAW);
    return b;
  }

  // Smooth normals, computed here so they need not be stored in the file.
  function normals(positions, indices) {
    const out = new Float32Array(positions.length);
    for (let i = 0; i < indices.length; i += 3) {
      const a = indices[i] * 3, b = indices[i + 1] * 3, c = indices[i + 2] * 3;
      const ux = positions[b] - positions[a], uy = positions[b + 1] - positions[a + 1], uz = positions[b + 2] - positions[a + 2];
      const vx = positions[c] - positions[a], vy = positions[c + 1] - positions[a + 1], vz = positions[c + 2] - positions[a + 2];
      const nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
      for (const k of [a, b, c]) { out[k] += nx; out[k + 1] += ny; out[k + 2] += nz; }
    }
    for (let i = 0; i < out.length; i += 3) {
      const length = Math.hypot(out[i], out[i + 1], out[i + 2]) || 1;
      out[i] /= length; out[i + 1] /= length; out[i + 2] /= length;
    }
    return out;
  }

  function load(data) {
    const headerLength = new DataView(data).getUint32(0, true);
    const header = JSON.parse(new TextDecoder().decode(new Uint8Array(data, 4, headerLength)));
    const base = 4 + headerLength;
    parts = header.map((h) => {
      const positions = new Int16Array(data, base + h.offset, h.vertices * 3);
      let start = base + h.offset + h.vertices * 6;
      start += (h.vertices * 6) % 4;
      const indices = new Uint16Array(data, start, h.indices);
      if (h.key !== "bone" && !keys.includes(h.key)) keys.push(h.key);
      return {
        key: h.key,
        count: h.indices,
        positions: buffer(gl.ARRAY_BUFFER, positions),
        normals: buffer(gl.ARRAY_BUFFER, normals(positions, indices)),
        indices: buffer(gl.ELEMENT_ARRAY_BUFFER, indices),
      };
    });
    status.hidden = true;
    draw();
  }

  function setCamera() {
    const cy = Math.cos(view.yaw), sy = Math.sin(view.yaw);
    const cp = Math.cos(view.pitch), sp = Math.sin(view.pitch);
    // Column-major: pitch about X after yaw about Y.
    gl.uniformMatrix3fv(un.rotation, false, [cy, sp * sy, -cp * sy, 0, cp, sp, sy, -sp * cy, cp * cy]);
    const aspect = canvas.width / canvas.height;
    const fit = Math.min(0.96, aspect * 1.7) * view.zoom;
    gl.uniform2f(un.scale, fit / aspect, fit);
    gl.uniform2f(un.pan, view.x, view.y);
  }

  function drawPart(part, rgb, alpha) {
    gl.bindBuffer(gl.ARRAY_BUFFER, part.positions);
    gl.vertexAttribPointer(at.position, 3, gl.SHORT, true, 0, 0);
    gl.bindBuffer(gl.ARRAY_BUFFER, part.normals);
    gl.vertexAttribPointer(at.normal, 3, gl.FLOAT, false, 0, 0);
    gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, part.indices);
    gl.uniform4f(un.color, rgb[0], rgb[1], rgb[2], alpha);
    gl.drawElements(gl.TRIANGLES, part.count, gl.UNSIGNED_SHORT, 0);
  }

  function frame(background) {
    const ratio = Math.min(window.devicePixelRatio || 1, 2);
    const w = Math.round(canvas.clientWidth * ratio), h = Math.round(canvas.clientHeight * ratio);
    if (canvas.width !== w || canvas.height !== h) { canvas.width = w; canvas.height = h; }
    gl.viewport(0, 0, w, h);
    gl.clearColor(background[0], background[1], background[2], 1);
    gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);
    gl.enable(gl.DEPTH_TEST);
    setCamera();
  }

  function paint() {
    queued = false;
    if (!canvas.clientWidth || !canvas.clientHeight) return;
    frame(colors.background);
    gl.uniform1f(un.flatColor, 0);
    for (const part of parts) {
      // Neighbouring muscles get slightly different shades so their borders read.
      const shade = 0.82 + 0.12 * (keys.indexOf(part.key) % 4);
      const rgb = part.key === selected ? colors.accent : part.key === "bone" ? [0.83, 0.8, 0.72]
        : [0.69 * shade, 0.29 * shade, 0.27 * shade];
      drawPart(part, rgb, 1);
    }
    // Let a deep or far-side selection show through what covers it.
    if (selected) {
      gl.disable(gl.DEPTH_TEST);
      gl.enable(gl.BLEND);
      gl.blendFunc(gl.SRC_ALPHA, gl.ONE_MINUS_SRC_ALPHA);
      for (const part of parts) if (part.key === selected) drawPart(part, colors.accent, 0.3);
      gl.disable(gl.BLEND);
    }
  }

  function draw() {
    if (!queued) { queued = true; requestAnimationFrame(paint); }
  }

  // Picking: draw each muscle in a unique flat colour and read the tapped pixel.
  function pick(clientX, clientY) {
    frame([0, 0, 0]);
    gl.uniform1f(un.flatColor, 1);
    for (const part of parts) drawPart(part, [(keys.indexOf(part.key) + 1) / 255, 0, 0], 1);
    const box = canvas.getBoundingClientRect();
    const pixel = new Uint8Array(4);
    gl.readPixels(
      Math.floor((clientX - box.left) / box.width * canvas.width),
      Math.floor((box.bottom - clientY) / box.height * canvas.height),
      1, 1, gl.RGBA, gl.UNSIGNED_BYTE, pixel,
    );
    selected = keys[pixel[0] - 1] || "";
    paint();
    host(selected);
  }

  const pointers = new Map();
  let travelled = 0, pinched = false;
  canvas.addEventListener("pointerdown", (e) => {
    canvas.setPointerCapture(e.pointerId);
    if (pointers.size === 0) { travelled = 0; pinched = false; }
    pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
  });
  canvas.addEventListener("pointermove", (e) => {
    const last = pointers.get(e.pointerId);
    if (!last) return;
    const dx = e.clientX - last.x, dy = e.clientY - last.y;
    if (pointers.size === 1) {
      travelled += Math.abs(dx) + Math.abs(dy);
      view.yaw += dx * 0.012;
      view.pitch = Math.max(-0.7, Math.min(0.7, view.pitch + dy * 0.006));
    } else if (pointers.size === 2) {
      pinched = true;
      const other = [...pointers].find(([id]) => id !== e.pointerId)[1];
      const before = Math.hypot(last.x - other.x, last.y - other.y);
      const after = Math.hypot(e.clientX - other.x, e.clientY - other.y);
      if (before > 0) view.zoom = Math.max(0.8, Math.min(5, view.zoom * after / before));
      const unit = 2 / (canvas.clientHeight * view.zoom);
      view.x += dx / 2 * unit;
      view.y = Math.max(-1, Math.min(1, view.y - dy / 2 * unit));
    }
    pointers.set(e.pointerId, { x: e.clientX, y: e.clientY });
    draw();
  });
  canvas.addEventListener("pointerup", (e) => {
    const tap = pointers.size === 1 && !pinched && travelled < 10;
    pointers.delete(e.pointerId);
    if (tap) pick(e.clientX, e.clientY);
  });
  canvas.addEventListener("pointercancel", (e) => pointers.delete(e.pointerId));
  window.addEventListener("resize", draw);
  new ResizeObserver(draw).observe(canvas);
  canvas.addEventListener("webglcontextlost", () => fail("the graphics memory was reset. Reopen this screen."));

  const hex = (value) => [1, 3, 5].map((i) => parseInt(value.slice(i, i + 2), 16) / 255);
  window.jim = {
    select(key) { selected = key; draw(); },
    face(back) { Object.assign(view, { yaw: back ? Math.PI : 0, pitch: 0, zoom: 1, x: 0, y: 0 }); draw(); },
    theme(background, accent) {
      colors.background = hex(background);
      colors.accent = hex(accent);
      document.body.style.background = background;
      draw();
    },
  };

  fetch("body.bin")
    .then((response) => response.arrayBuffer())
    .then((data) => { load(data); window.Android && window.Android.onReady(); })
    .catch((error) => fail(error.message));
})();
