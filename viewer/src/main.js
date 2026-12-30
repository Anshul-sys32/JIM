import * as THREE from "three";
import { GLTFLoader } from "three/addons/loaders/GLTFLoader.js";
import { OrbitControls } from "three/addons/controls/OrbitControls.js";

const canvas = document.querySelector("#stage");
const status = document.querySelector("#status");
const params = new URLSearchParams(location.search);
const exercise = params.get("exercise") || "push_up";
const assets = { push_up: "exercises/push_up.glb" };

const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true, powerPreference: "low-power" });
renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.75));
renderer.outputColorSpace = THREE.SRGBColorSpace;
renderer.toneMapping = THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = 1.12;

const scene = new THREE.Scene();
const camera = new THREE.PerspectiveCamera(32, 1, 0.01, 100);
camera.position.set(2.8, 1.9, 3.4);
scene.add(new THREE.HemisphereLight(0xe7f0ff, 0x273126, 2.1));
const key = new THREE.DirectionalLight(0xffffff, 2.4);
key.position.set(3, 5, 4);
scene.add(key);
const rim = new THREE.DirectionalLight(0xc6f36b, 1.1);
rim.position.set(-3, 2, -2);
scene.add(rim);

const controls = new OrbitControls(camera, renderer.domElement);
controls.enableDamping = true;
controls.enablePan = false;
controls.minDistance = 1.5;
controls.maxDistance = 8;
controls.minPolarAngle = 0.25;
controls.maxPolarAngle = Math.PI * 0.48;
controls.autoRotate = false;

let mixer = null;
let lastTime = 0;
let resizeObserver = null;

function resize() {
  const width = Math.max(1, canvas.clientWidth);
  const height = Math.max(1, canvas.clientHeight);
  renderer.setSize(width, height, false);
  camera.aspect = width / height;
  camera.updateProjectionMatrix();
}

function fail(message) {
  status.textContent = message;
  status.hidden = false;
}

const source = assets[exercise];
if (!source) {
  fail("A verified 3D animation is not available for this exercise yet.");
} else {
  status.textContent = "Loading 3D movement…";
  new GLTFLoader().load(source, (gltf) => {
    const model = gltf.scene;
    scene.add(model);
    const bounds = new THREE.Box3().setFromObject(model);
    const center = bounds.getCenter(new THREE.Vector3());
    const sphere = bounds.getBoundingSphere(new THREE.Sphere());
    model.position.sub(center);
    controls.target.set(0, 0, 0);
    const distance = Math.max(2.4, sphere.radius * 2.9);
    camera.position.set(distance * 0.82, distance * 0.48, distance);
    camera.near = Math.max(0.01, sphere.radius / 100);
    camera.far = sphere.radius * 30;
    camera.updateProjectionMatrix();
    controls.update();

    if (gltf.animations.length) {
      mixer = new THREE.AnimationMixer(model);
      const clip = gltf.animations[0];
      mixer.clipAction(clip).play();
      status.hidden = true;
    } else {
      fail("This 3D asset contains no playable movement clip.");
    }
  }, undefined, () => fail("The 3D exercise asset could not be loaded."));
}

resizeObserver = new ResizeObserver(resize);
resizeObserver.observe(canvas);
resize();
function frame(now) {
  requestAnimationFrame(frame);
  const delta = lastTime ? Math.min((now - lastTime) / 1000, 0.05) : 0;
  lastTime = now;
  if (mixer) mixer.update(delta);
  controls.update();
  renderer.render(scene, camera);
}
requestAnimationFrame(frame);
