const fs = require('fs');
const path = require('path');

function fail(message) {
    throw new Error(message);
}

if (process.argv.length !== 6 && process.argv.length !== 7) {
    fail('Usage: node generateScene.js <scene.xml> <output-dir> <package> <class-name> [declarations.css]');
}

const inputPath = path.resolve(process.argv[2]);
const outputDir = path.resolve(process.argv[3]);
const packageName = process.argv[4];
const className = process.argv[5];
const declarationsPath = process.argv[6] ? path.resolve(process.argv[6]) : null;
const xml = fs.readFileSync(inputPath, 'utf8');
const cssVariables = Object.create(null);

if (!/^[A-Za-z_$][\w$]*(\.[A-Za-z_$][\w$]*)*$/.test(packageName)) {
    fail(`Invalid Java package name: ${packageName}`);
}
if (!/^[A-Za-z_$][\w$]*$/.test(className)) {
    fail(`Invalid Java class name: ${className}`);
}

function decodeEntities(value) {
    const decoded = value.replace(/&([^;]+);/g, (entity, name) => {
        if (name === 'amp') return '&';
        if (name === 'lt') return '<';
        if (name === 'gt') return '>';
        if (name === 'quot') return '"';
        if (name === 'apos') return "'";
        if (/^#\d+$/.test(name)) return String.fromCodePoint(Number(name.substring(1)));
        if (/^#x[0-9a-f]+$/i.test(name)) return String.fromCodePoint(parseInt(name.substring(2), 16));
        fail(`Unsupported XML entity: &${name};`);
    });
    if (decoded.indexOf('&') >= 0 && /&(?!amp;|lt;|gt;|quot;|apos;|#\d+;|#x[0-9a-f]+;)/i.test(value)) {
        fail('Malformed or unsupported XML entity');
    }
    return decoded;
}

function parseXml(source) {
    const root = { name: '#document', attributes: {}, children: [], text: '' };
    const stack = [root];
    const tokenPattern = /<!--[\s\S]*?-->|<\?[\s\S]*?\?>|<!DOCTYPE[\s\S]*?>|<\/[^>]+>|<[^>]+>|[^<]+/g;
    let match;
    let consumed = 0;

    while ((match = tokenPattern.exec(source)) !== null) {
        if (match.index !== consumed) fail(`Malformed XML near character ${consumed}`);
        consumed = tokenPattern.lastIndex;
        const token = match[0];
        if (token.indexOf('<!--') === 0 || token.indexOf('<?') === 0 || token.indexOf('<!DOCTYPE') === 0) continue;

        if (token.indexOf('</') === 0) {
            const close = token.match(/^<\/\s*([A-Za-z][\w.-]*)\s*>$/);
            if (!close || stack.length === 1 || stack[stack.length - 1].name !== close[1]) {
                fail(`Unexpected closing XML tag: ${token}`);
            }
            stack.pop();
        } else if (token.charAt(0) === '<') {
            const open = token.match(/^<\s*([A-Za-z][\w.-]*)([\s\S]*?)\s*(\/?)>$/);
            if (!open) fail(`Malformed XML tag: ${token}`);

            const node = { name: open[1], attributes: {}, children: [], text: '' };
            const attributes = open[2];
            const attributePattern = /\s*([A-Za-z][\w.:-]*)\s*=\s*("([^"]*)"|'([^']*)')/gy;
            let offset = 0;
            while (offset < attributes.length) {
                attributePattern.lastIndex = offset;
                const attribute = attributePattern.exec(attributes);
                if (!attribute) {
                    if (attributes.substring(offset).trim() === '') break;
                    fail(`Malformed attributes in <${node.name}>`);
                }
                if (attribute[1] === 'xmlns' || attribute[1].indexOf('xmlns:') === 0
                        || attribute[1] === 'xsi:noNamespaceSchemaLocation') {
                    offset = attributePattern.lastIndex;
                    continue;
                }
                if (Object.prototype.hasOwnProperty.call(node.attributes, attribute[1])) {
                    fail(`Duplicate attribute "${attribute[1]}" on <${node.name}>`);
                }
                node.attributes[attribute[1]] = decodeEntities(attribute[3] === undefined ? attribute[4] : attribute[3]);
                offset = attributePattern.lastIndex;
            }

            stack[stack.length - 1].children.push(node);
            if (!open[3]) stack.push(node);
        } else {
            stack[stack.length - 1].text += decodeEntities(token);
        }
    }

    if (consumed !== source.length) fail(`Malformed XML near character ${consumed}`);
    if (stack.length !== 1) fail(`Unclosed XML tag: <${stack[stack.length - 1].name}>`);
    if (root.children.length !== 1 || root.children[0].name !== 'scene') {
        fail('The document root must be <scene>');
    }
    return root.children[0];
}

function assertAttributes(node, allowed) {
    Object.keys(node.attributes).forEach((name) => {
        if (allowed.indexOf(name) < 0) fail(`Unknown attribute "${name}" on <${node.name}>`);
    });
}

function loadCssVariables(filePath) {
    if (!filePath) return;
    const source = fs.readFileSync(filePath, 'utf8').replace(/\/\*[\s\S]*?\*\//g, '');
    const rootMatch = source.match(/:root\s*\{([\s\S]*?)\}/);
    if (!rootMatch) fail(`${filePath} must contain a :root { ... } block`);

    rootMatch[1].split(';').forEach((declaration) => {
        if (declaration.trim() === '') return;
        const match = declaration.match(/^\s*(--[A-Za-z0-9_-]+)\s*:\s*(.*?)\s*$/);
        if (!match) fail(`Invalid CSS variable declaration "${declaration.trim()}"`);
        if (Object.prototype.hasOwnProperty.call(cssVariables, match[1])) {
            fail(`Duplicate CSS variable "${match[1]}"`);
        }
        cssVariables[match[1]] = match[2];
    });
}

const javaKeywords = new Set([
    'abstract', 'assert', 'boolean', 'break', 'byte', 'case', 'catch', 'char',
    'class', 'const', 'continue', 'default', 'do', 'double', 'else', 'enum',
    'extends', 'final', 'finally', 'float', 'for', 'goto', 'if', 'implements',
    'import', 'instanceof', 'int', 'interface', 'long', 'native', 'new',
    'package', 'private', 'protected', 'public', 'return', 'short', 'static',
    'strictfp', 'super', 'switch', 'synchronized', 'this', 'throw', 'throws',
    'transient', 'try', 'void', 'volatile', 'while', 'true', 'false', 'null', '_'
]);

function collectIds(node, ids) {
    if (node.name !== 'scene') {
        const id = node.attributes.id;
        if (id !== undefined) {
            if (!/^[A-Za-z_$][\w$]*$/.test(id) || javaKeywords.has(id)) {
                fail(`id "${id}" must be a valid non-keyword Java field name`);
            }
            if (ids[id]) fail(`Duplicate element id "${id}"`);
            const elementTypes = {
                linearLayout: 'LinearLayout',
                frameLayout: 'FrameLayout',
                button: 'Button',
                textLabel: 'TextLabel'
            };
            ids[id] = elementTypes[node.name];
        }
    }
    node.children.forEach((child) => collectIds(child, ids));
}

function integer(value, label, minimum) {
    if (!/^-?\d+$/.test(value)) fail(`${label} must be an integer`);
    const result = Number(value);
    if (!Number.isSafeInteger(result) || result < minimum) fail(`${label} is out of range`);
    return result;
}

function sizeExpression(value, axis, variable) {
    if (value === 'match_parent') return `${variable}.set${axis}(BaseUIElement.SIZE_MATCH_PARENT, BaseUIElement.UNITS_PX);`;
    if (value === 'wrap_content') return `${variable}.set${axis}(BaseUIElement.SIZE_WRAP_CONTENT, BaseUIElement.UNITS_PX);`;

    const percent = value.match(/^(100|[1-9]?\d)%$/);
    if (percent) return `${variable}.set${axis}(${Number(percent[1])}, BaseUIElement.UNITS_PERCENT);`;

    const pixels = value.match(/^(\d+)(?:px)?$/);
    if (!pixels) fail(`Invalid ${axis.toLowerCase()} value "${value}"`);
    return `${variable}.set${axis}(${integer(pixels[1], axis, 0)}, BaseUIElement.UNITS_PX);`;
}

function fourValues(value, attribute) {
    const parts = value.split(',');
    if (parts.length !== 4) fail(`${attribute} must contain top,right,bottom,left`);
    return parts.map((part) => integer(part.trim(), attribute, 0));
}

function colorExpression(value, variable, setter) {
    const colors = {
        black: '000000', silver: 'C0C0C0', gray: '808080', white: 'FFFFFF',
        maroon: '800000', red: 'FF0000', purple: '800080', fuchsia: 'FF00FF',
        green: '008000', lime: '00FF00', olive: '808000', yellow: 'FFFF00',
        navy: '000080', blue: '0000FF', teal: '008080', aqua: '00FFFF',
        orange: 'FFA500'
    };
    const reference = value.match(/^var\(\s*(--[A-Za-z0-9_-]+)\s*\)$/);
    if (reference) {
        if (!Object.prototype.hasOwnProperty.call(cssVariables, reference[1])) {
            fail(`Undefined CSS variable "${reference[1]}"`);
        }
        value = cssVariables[reference[1]];
    }

    let hex = value.replace(/^#/, '');
    if (/^[a-f0-9]{3}$/i.test(hex) && value.charAt(0) === '#') {
        hex = hex.charAt(0) + hex.charAt(0) + hex.charAt(1) + hex.charAt(1) + hex.charAt(2) + hex.charAt(2);
    } else if (!/^[a-f0-9]{6}$/i.test(hex) || value.charAt(0) !== '#') {
        hex = colors[value.toLowerCase()];
    }
    if (!hex) fail(`${setter} must be a supported CSS color`);
    const red = parseInt(hex.substring(0, 2), 16);
    const green = parseInt(hex.substring(2, 4), 16);
    const blue = parseInt(hex.substring(4, 6), 16);
    return `${variable}.${setter}(new Color().setRGB(${red}, ${green}, ${blue}));`;
}

function parseStyle(style) {
    const parsed = Object.create(null);
    const propertyNames = {
        'background-color': 'bgColor',
        'border-color': 'borderColor'
    };
    style.split(';').forEach((declaration) => {
        if (declaration.trim() === '') return;
        const separator = declaration.indexOf(':');
        if (separator < 1) fail(`Invalid style declaration "${declaration.trim()}"`);
        const name = declaration.substring(0, separator).trim().toLowerCase();
        const property = propertyNames[name];
        const value = declaration.substring(separator + 1).trim();
        if (!property) fail(`Unsupported style property "${name}"`);
        if (Object.prototype.hasOwnProperty.call(parsed, property)) {
            fail(`Duplicate style property "${name}"`);
        }
        colorExpression(value, 'element', property);
        parsed[property] = value;
    });
    return parsed;
}

function javaString(value) {
    return '"' + value
        .replace(/\\/g, '\\\\')
        .replace(/"/g, '\\"')
        .replace(/\r/g, '\\r')
        .replace(/\n/g, '\\n')
        .replace(/\t/g, '\\t') + '"';
}

const lines = [];
let nextId = 0;

function emit(indent, text) {
    lines.push('    '.repeat(indent) + text);
}

function emitProperties(node, variable, indent) {
    const a = node.attributes;
    if (a.width !== undefined) emit(indent, sizeExpression(a.width, 'Width', variable));
    if (a.height !== undefined) emit(indent, sizeExpression(a.height, 'Height', variable));
    if (a.margin !== undefined) emit(indent, `${variable}.setMargin(${fourValues(a.margin, 'margin').join(', ')});`);
    if (a.padding !== undefined) emit(indent, `${variable}.setPadding(${fourValues(a.padding, 'padding').join(', ')});`);
    if (a.weight !== undefined) emit(indent, `${variable}.setWeight(${integer(a.weight, 'weight', 0)});`);
    if (a.backgroundPattern !== undefined) emit(indent, `${variable}.setBackgroundPattern(Image.createImage("${a.backgroundPattern}"));`);
    if (node.name === 'linearLayout') {
        const horizontal = a.horizontalAlign;
        const vertical = a.verticalAlign;
        const horizontalValues = { left: 'ALIGN_LEFT', center: 'ALIGN_CENTER', right: 'ALIGN_RIGHT' };
        const verticalValues = { top: 'ALIGN_TOP', center: 'ALIGN_CENTER_VERTICAL', bottom: 'ALIGN_BOTTOM' };
        if (horizontal && !horizontalValues[horizontal]) fail(`Invalid horizontalAlign "${horizontal}"`);
        if (vertical && !verticalValues[vertical]) fail(`Invalid verticalAlign "${vertical}"`);
        if (horizontal) emit(indent, `${variable}.setHorizontalAlign(LinearLayout.${horizontalValues[horizontal]});`);
        if (vertical) emit(indent, `${variable}.setVerticalAlign(LinearLayout.${verticalValues[vertical]});`);
    }
    if (a.bgColor !== undefined) emit(indent, colorExpression(a.bgColor, variable, 'setBgColor'));
    if (a.borderColor !== undefined) emit(indent, colorExpression(a.borderColor, variable, 'setBorderColor'));
    if (a.style !== undefined) {
        const style = parseStyle(a.style);
        if (style.bgColor !== undefined) emit(indent, colorExpression(style.bgColor, variable, 'setBgColor'));
        if (style.borderColor !== undefined) emit(indent, colorExpression(style.borderColor, variable, 'setBorderColor'));
    }

    if (node.name === 'textLabel' || node.name === 'button') {
        const horizontal = a.horizontalAlign;
        const vertical = a.verticalAlign;
        const horizontalValues = { left: 'ALIGN_LEFT', center: 'ALIGN_CENTER', right: 'ALIGN_RIGHT' };
        const verticalValues = { top: 'ALIGN_TOP', middle: 'ALIGN_MIDDLE', bottom: 'ALIGN_BOTTOM' };
        if (horizontal && !horizontalValues[horizontal]) fail(`Invalid horizontalAlign "${horizontal}"`);
        if (vertical && !verticalValues[vertical]) fail(`Invalid verticalAlign "${vertical}"`);
        if (horizontal) emit(indent, `${variable}.setHorizontalAlignment(TextLabel.${horizontalValues[horizontal]});`);
        if (vertical) emit(indent, `${variable}.setVerticalAlignment(TextLabel.${verticalValues[vertical]});`);
    }
    if (a.action!==undefined) {
        emit(indent, `${variable}.setAction("${a.action}");`);
    }
}

function emitElement(node, parentVariable, indent) {
    if (node.name !== 'linearLayout' && node.name !== 'frameLayout'
            && node.name !== 'textLabel' && node.name !== 'button') {
        fail(`Unsupported UI element <${node.name}>`);
    }

    const variable = `element${nextId++}`;
    if (node.name === 'linearLayout') {
        assertAttributes(node, ['id', 'orientation', 'width', 'height', 'margin', 'padding',
            'weight', 'horizontalAlign', 'verticalAlign', 'bgColor', 'borderColor', 'style', 'backgroundPattern']);
        if (node.text.trim() !== '') fail('<linearLayout> cannot contain text');
        const orientation = node.attributes.orientation || 'horizontal';
        const orientationValues = { horizontal: 'HORIZONTAL', vertical: 'VERTICAL' };
        if (!orientationValues[orientation]) fail(`Invalid orientation "${orientation}"`);
        emit(indent, `LinearLayout ${variable} = new LinearLayout(LinearLayout.${orientationValues[orientation]});`);
    } else if (node.name === 'frameLayout') {
        assertAttributes(node, ['id', 'width', 'height', 'margin', 'padding', 'weight',
            'bgColor', 'borderColor', 'style']);
        if (node.text.trim() !== '') fail('<frameLayout> cannot contain text');
        emit(indent, `FrameLayout ${variable} = new FrameLayout();`);
    } else {
        assertAttributes(node, ['id', 'width', 'height', 'margin', 'padding', 'weight',
            'horizontalAlign', 'verticalAlign', 'bgColor', 'borderColor', 'style', 'action']);
        if (node.children.length !== 0) fail(`<${node.name}> cannot contain nested elements`);
        const text = node.text.trim().split(' ').map(it=>it.trim()).filter(it=>it.length).join(' ');
        emit(indent, `${node.name === 'button' ? 'Button' : 'TextLabel'} ${variable} = new ${node.name === 'button' ? 'Button' : 'TextLabel'}(font);`);
        emit(indent, `${variable}.setText(${javaString(text)});`);
    }

    emitProperties(node, variable, indent);
    if (node.attributes.id !== undefined) {
        emit(indent, `${className}.${node.attributes.id} = ${variable};`);
    }
    emit(indent, `${parentVariable}.addControl(${variable});`);

    node.children.forEach((child) => emitElement(child, variable, indent));
}

const scene = parseXml(xml);
loadCssVariables(declarationsPath);
assertAttributes(scene, []);
if (scene.text.trim() !== '') fail('<scene> cannot contain text');
if (scene.children.length === 0) fail('<scene> must contain at least one UI element');
const ids = Object.create(null);
collectIds(scene, ids);

lines.push(`package ${packageName};`, '');
lines.push('import com.agent.nano.ui.BaseScene;');
lines.push('import com.agent.nano.ui.BaseUIElement;');
lines.push('import com.agent.nano.ui.Color;');
lines.push('import com.agent.nano.ui.FrameLayout;');
lines.push('import com.agent.nano.ui.LinearLayout;');
lines.push('import com.agent.nano.ui.control.Button;');
lines.push('import com.agent.nano.ui.control.TextLabel;');
lines.push('import com.agent.nano.ui.font.BaseFont;', '');
lines.push('import javax.microedition.lcdui.Image;', '');
lines.push('import java.io.IOException;', '');
lines.push('// Generated by scripts/generateScene.js. Do not edit by hand.');
lines.push(`public final class ${className} {`);
Object.keys(ids).forEach((id) => {
    lines.push(`    public static ${ids[id]} ${id};`);
});
if (Object.keys(ids).length > 0) lines.push('');
lines.push(`    private ${className}() {`);
lines.push('    }', '');
lines.push('    public static void populate(BaseScene scene, BaseFont font) throws IOException {');
scene.children.forEach((child) => emitElement(child, 'scene', 2));
lines.push('    }', '}','');

const outputPath = path.join(outputDir, ...packageName.split('.'), `${className}.java`);
fs.mkdirSync(path.dirname(outputPath), { recursive: true });
fs.writeFileSync(outputPath, lines.join('\n'), 'utf8');
console.log(`Generated ${outputPath}`);
