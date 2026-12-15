'use strict'
const canvas = document.getElementById('canvas_XYR')
const correctX = ['-3', '-2', '-1', '0', '1', '2', '3', '4', '5']
const correctR = ['1', '2', '3', '4', '5']
const ctx = canvas.getContext('2d')
const selectR = document.getElementById('point:r')
const submitButton = document.getElementById('point:submitButton')
const settings = document.getElementById('settings').dataset
const centerX = canvas.width / 2
const centerY = canvas.height / 2
const blueCol = '#4671f1'
const areaAlpha = 0.15

const errorX = document.getElementById('errorX')
const errorY = document.getElementById('errorY')
const errorR = document.getElementById('errorR')

function isArchive() {
	return document.getElementById('plotData').dataset.legacy === 'true'
}

function pxPerWidthR(r) {
	const area = document.getElementById('plotData').dataset
	const shift = Math.max(Math.abs(area.dx), Math.abs(area.dy))
	const angle = Number(area.angle) * Math.PI / 180
	const extent = r * (Math.abs(Math.sin(angle)) + Math.abs(Math.cos(angle)))
	return centerX / (Math.max(5, shift + extent) + 1)
}

function getCheckedValue(name) {
	const checked = document.querySelectorAll(`input[name="${name}"]:checked`)
	if (checked.length !== 1) return null
	return checked[0].value
}

function XtoCanvas(x, R) {
	return centerX + x * pxPerWidthR(R)
}

function YtoCanvas(y, R) {
	return centerY - y * pxPerWidthR(R)
}

function drawArea(r, scale) {
	const area = document.getElementById('plotData').dataset
	ctx.save()
	ctx.translate(centerX + area.dx * scale, centerY - area.dy * scale)
	ctx.rotate(-area.angle * Math.PI / 180)
	ctx.translate(-centerX, -centerY)

	let radius = r / 2
	let width = r
	let triangleX = r
	if (isArchive()) {
		radius = r
		width = r / 2
		triangleX = -r / 2
	}

	ctx.beginPath()
	ctx.moveTo(centerX, centerY)
	ctx.arc(centerX, centerY, radius * scale, 1.5 * Math.PI, 2 * Math.PI)
	ctx.closePath()

	ctx.rect(centerX - width * scale, centerY - r * scale, width * scale, r * scale)

	ctx.moveTo(centerX, centerY)
	ctx.lineTo(centerX + triangleX * scale, centerY)
	ctx.lineTo(centerX, centerY + r * scale)
	ctx.closePath()

	ctx.globalAlpha = areaAlpha
	ctx.fill()
	ctx.globalAlpha = 1
	ctx.stroke()
	ctx.restore()
}

function drawMarks(value, label, scale) {
	const d = value * scale
	const lineSize = 5

	ctx.fillText(`${label}`, centerX + 4, centerY - d)
	ctx.fillText(`-${label}`, centerX + 4, centerY + d)
	ctx.fillText(`${label}`, centerX + d, centerY - 10)
	ctx.fillText(`-${label}`, centerX - d, centerY - 10)

	ctx.beginPath()
	ctx.moveTo(centerX - lineSize, centerY - d)
	ctx.lineTo(centerX + lineSize, centerY - d)
	ctx.moveTo(centerX - lineSize, centerY + d)
	ctx.lineTo(centerX + lineSize, centerY + d)
	ctx.moveTo(centerX + d, centerY - lineSize)
	ctx.lineTo(centerX + d, centerY + lineSize)
	ctx.moveTo(centerX - d, centerY - lineSize)
	ctx.lineTo(centerX - d, centerY + lineSize)
	ctx.stroke()
}

function drawCoordinate() {
	const hasRadius = correctR.includes(selectR.value)
	const r = hasRadius ? Number(selectR.value) : 5
	const scale = pxPerWidthR(r)
	document.getElementById('archive').hidden = !isArchive()
	submitButton.disabled = isArchive()
	document.getElementById('upload').disabled = isArchive()

	ctx.clearRect(0, 0, canvas.width, canvas.height)
	ctx.strokeStyle = blueCol
	ctx.fillStyle = blueCol
	ctx.lineWidth = 1
	drawArea(r, scale)

	ctx.strokeStyle = '#000000'
	ctx.lineWidth = 1

	ctx.beginPath()
	ctx.moveTo(0, centerY)
	ctx.lineTo(canvas.width, centerY)
	ctx.stroke()

	ctx.beginPath()
	ctx.moveTo(centerX, canvas.height)
	ctx.lineTo(centerX, 0)
	ctx.stroke()

	ctx.fillStyle = 'black'
	ctx.font = '16px Arial'
	ctx.textBaseline = 'middle'

	ctx.fillText('y', centerX + 4, 10)
	ctx.fillText('x', canvas.width - 10, centerY - 10)

	drawMarks(r, hasRadius ? r : 'R', scale)
	if (r * scale / 2 > 24) {
		drawMarks(r / 2, hasRadius ? r / 2 : 'R/2', scale)
	}

	const arrowSize = 5
	ctx.beginPath()
	ctx.moveTo(canvas.width, centerY)
	ctx.lineTo(canvas.width - arrowSize, centerY - arrowSize)
	ctx.lineTo(canvas.width - arrowSize, centerY + arrowSize)
	ctx.closePath()
	ctx.fill()

	ctx.beginPath()
	ctx.moveTo(centerX, 0)
	ctx.lineTo(centerX - arrowSize, arrowSize)
	ctx.lineTo(centerX + arrowSize, arrowSize)
	ctx.closePath()
	ctx.fill()

	if (hasRadius) {
		const points = JSON.parse(document.getElementById('plotData').textContent)
		drawPoints(points, r)
	}
}

function drawPoint(x, y, scaleR, isHit, radius) {
	const X = XtoCanvas(x, scaleR)
	const Y = YtoCanvas(y, scaleR)

	ctx.beginPath()
	ctx.strokeStyle = 'black'
	ctx.lineWidth = 1
	ctx.arc(X, Y, radius, 0, Math.PI * 2)
	ctx.fillStyle = isHit ? '#00ff15' : '#ff0000'
	ctx.fill()
	ctx.stroke()
}

function drawPoints(points, r) {
	for (const [x, y, radius, hit] of points) {
		if (radius === r) drawPoint(x, y, r, hit, 5)
	}
}

function showError(errStr, elem) {
	elem.textContent = errStr
	elem.setAttribute('class', 'error-message visible')
}

function hideError(elem) {
	elem.setAttribute('class', 'error-message')
}

function hideErrors() {
	hideError(errorX)
	hideError(errorY)
	hideError(errorR)
}

window.validateForms = function () {
	hideErrors()
	let flag = true
	const X = getCheckedValue('point:x')
	if (X === null) {
		showError('Выберите значение X', errorX)
		flag = false
	} else if (!correctX.includes(X)) {
		showError(`Некорректное значение X: ${X}`, errorX)
		flag = false
	}

	const coord_Y = document.getElementById('point:y:textY')
	if (!coord_Y.value || !coord_Y.checkValidity()) {
		showError('Введите число строго между −3 и 5.', errorY)
		flag = false
	}

	if (!correctR.includes(selectR.value)) {
		showError('Выберите значение R.', errorR)
		flag = false
	}
	return flag
}

selectR.addEventListener('change', function () {
	hideError(errorR)
	drawCoordinate()
})

canvas.addEventListener('click', function (event) {
	if (isArchive()) return
	if (!correctR.includes(selectR.value)) {
		showError('Сначала выберите R.', errorR)
		return
	}

	const rect = canvas.getBoundingClientRect()
	const padding = parseFloat(getComputedStyle(canvas).paddingLeft)
	const pixelX = (event.clientX - rect.left - padding) * canvas.width / (rect.width - 2 * padding)
	const pixelY = (event.clientY - rect.top - padding) * canvas.height / (rect.height - 2 * padding)
	const scale = pxPerWidthR(Number(selectR.value))
	const x = (pixelX - centerX) / scale
	const y = (centerY - pixelY) / scale

	const nearestX = Math.max(-3, Math.min(5, Math.round(x)))
	for (const radio of document.querySelectorAll('input[name="point:x"]')) {
		radio.checked = Number(radio.value) === nearestX
	}
	document.getElementById('point:y:textY').value = Math.max(-2.99, Math.min(4.99, y)).toFixed(2)
	submitButton.click()
})

window.afterUpdate = function (event) {
	if (event.status === 'success') drawCoordinate()
}

let lastFile
let lastVersion
let key

document.getElementById('upload').addEventListener('click', async function () {
	const status = document.getElementById('batchStatus')
	const file = document.getElementById('batch').files[0]
	if (!file || file.size > 256 * 1024) {
		status.textContent = 'Выберите JSON-файл размером до 256 КиБ.'
		return
	}
	if (isArchive()) return
	const version = document.getElementById('point:area').value
	if (file !== lastFile || lastVersion !== version) {
		key = Array.from(crypto.getRandomValues(new Uint32Array(4))).join('-')
		lastFile = file
		lastVersion = version
	}
	this.disabled = true
	try {
		const response = await fetch(settings.context + '/api/check?version=' + encodeURIComponent(version), {
			method: 'POST',
			headers: { 'Content-Type': 'application/json', 'X-CSRF-Token': settings.csrf, 'Idempotency-Key': key },
			body: file
		})
		if (!response.headers.get('Content-Type')?.includes('application/json')) {
			throw new Error('HTTP ' + response.status + '. Проверьте, действует ли сеанс.')
		}
		const data = await response.json()
		if (!response.ok) throw new Error(data.error)
		status.textContent = 'Точек в результате: ' + data.results.length
		document.getElementById('history:refresh').click()
	} catch (error) {
		status.textContent = error.message
	} finally {
		this.disabled = isArchive()
	}
})

let retry = 1000
let socket
let reconnectTimer
let refreshTimer
let leaving = false

function connect() {
	const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
	socket = new WebSocket(protocol + '//' + location.host + settings.context + '/events')
	socket.onmessage = function (event) {
		if (event.data === 'ready') retry = 1000
		clearTimeout(refreshTimer)
		refreshTimer = setTimeout(function () { document.getElementById('history:refresh').click() }, 80)
	}
	socket.onclose = function (event) {
		if (leaving || event.code === 1008) return
		reconnectTimer = setTimeout(connect, retry)
		retry = Math.min(15000, retry * 2)
	}
}

window.addEventListener('pagehide', function () {
	leaving = true
	clearTimeout(reconnectTimer)
	clearTimeout(refreshTimer)
	socket.close()
})

window.addEventListener('pageshow', function (event) {
	if (event.persisted) {
		leaving = false
		connect()
	}
})

drawCoordinate()
connect()
