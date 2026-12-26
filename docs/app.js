(() => {
  const SVG_NS = 'http://www.w3.org/2000/svg';

  const PET_PATHS = {
    shadow: 'M 64 175 A 36 7.5 0 1 0 136 175 A 36 7.5 0 1 0 64 175 Z',
    tailCat: 'M 120 151 C 145 154 167 141 170 113 C 171 100 157 96 153 108 C 149 124 137 137 119 141 Z',
    tailCurl: 'M 120 147 C 146 148 160 127 150 110 C 142 99 126 107 131 120 C 134 128 126 135 119 136 Z',
    tailWag: 'M 120 149 C 141 149 158 134 161 114 C 162 105 151 102 147 111 C 143 124 133 134 119 138 Z',
    backPaws: 'M 76 149 C 72 162 76 174 85 174 C 93 174 96 167 95 152 Z M 105 152 C 104 167 107 174 115 174 C 124 174 128 162 124 149 Z',
    pawSocks: 'M 76 165 C 76 171 80 172 85 172 C 90 172 93 170 93 165 Z M 107 165 C 107 170 110 172 115 172 C 120 172 124 171 124 165 Z',
    body: 'M 76 120 C 76 108 86 105 100 105 C 114 105 124 108 124 120 L 128 143 C 129 156 118 162 100 162 C 82 162 71 156 72 143 Z',
    chinShadow: 'M 80 113 Q 100 123 120 113 Q 100 117 80 113 Z',
    belly: 'M 84 137 A 16 18 0 1 0 116 137 A 16 18 0 1 0 84 137 Z',
    collar: 'M 79 111 Q 100 120 121 111',
    collarBell: 'M 95 118.5 A 5 5 0 1 0 105 118.5 A 5 5 0 1 0 95 118.5 Z',
    frontPaws: 'M 77 119 C 66 125 63 137 69 144 C 73 148 80 144 82 135 C 83 128 81 122 77 119 Z M 123 119 C 134 125 137 137 131 144 C 127 148 120 144 118 135 C 117 128 119 122 123 119 Z',
    earsCat: 'M 47 64 C 41 41 44 19 54 16 C 65 13 78 28 85 44 Z M 153 64 C 159 41 156 19 146 16 C 135 13 122 28 115 44 Z',
    earsCatInner: 'M 52 55 C 49 40 51 27 57 25 C 63 24 72 34 77 45 Z M 148 55 C 151 40 149 27 143 25 C 137 24 128 34 123 45 Z',
    earsDogPointed: 'M 46 65 C 40 40 45 16 57 15 C 69 14 79 31 84 45 Z M 154 65 C 160 40 155 16 143 15 C 131 14 121 31 116 45 Z',
    earsDogPointedInner: 'M 52 56 C 49 40 52 24 59 23 C 66 23 73 35 77 46 Z M 148 56 C 151 40 148 24 141 23 C 134 23 127 35 123 46 Z',
    earsDogFloppy: 'M 51 53 C 36 53 29 73 34 94 C 37 104 49 102 51 89 C 53 76 55 65 51 53 Z M 149 53 C 164 53 171 73 166 94 C 163 104 151 102 149 89 C 147 76 145 65 149 53 Z',
    earsDogButton: 'M 49 60 C 37 45 38 25 50 23 C 63 21 75 33 79 46 Z M 151 60 C 163 45 162 25 150 23 C 137 21 125 33 121 46 Z',
    head: 'M 42 84 C 42 52 65 37 100 37 C 135 37 158 52 158 84 C 158 106 138 117 100 117 C 62 117 42 106 42 84 Z',
    headHighlight: 'M 64 51 Q 100 39 136 51 Q 100 45 64 51 Z',
    muzzle: 'M 79 97 C 79 88 90 85 100 88 C 110 85 121 88 121 97 C 121 106 110 110 100 107 C 90 110 79 106 79 97 Z',
    markTabby: 'M 92 41 L 92 54 M 100 39 L 100 56 M 108 41 L 108 54 M 46 79 L 58 82 M 48 88 L 60 89 M 154 79 L 142 82 M 152 88 L 140 89',
    markSpots: 'M 57 55 A 9.5 7.5 0 1 0 76 55 A 9.5 7.5 0 1 0 57 55 Z M 129 61 A 7.5 6 0 1 0 144 61 A 7.5 6 0 1 0 129 61 Z M 105 130 A 8.5 7 0 1 0 122 130 A 8.5 7 0 1 0 105 130 Z M 78 142 A 6.5 5 0 1 0 91 142 A 6.5 5 0 1 0 78 142 Z',
    markMask: 'M 79 95 A 21 13.5 0 1 0 121 95 A 21 13.5 0 1 0 79 95 Z',
    cheeks: 'M 49 93 A 9.5 5 0 1 0 68 93 A 9.5 5 0 1 0 49 93 Z M 132 93 A 9.5 5 0 1 0 151 93 A 9.5 5 0 1 0 132 93 Z',
    eyesOpen: 'M 64.5 78 A 10.5 11.5 0 1 0 85.5 78 A 10.5 11.5 0 1 0 64.5 78 Z M 114.5 78 A 10.5 11.5 0 1 0 135.5 78 A 10.5 11.5 0 1 0 114.5 78 Z',
    eyesIris: 'M 67 81 A 8 7.5 0 0 0 83 81 A 8 4.4 0 0 1 67 81 Z M 117 81 A 8 7.5 0 0 0 133 81 A 8 4.4 0 0 1 117 81 Z',
    eyesLash: 'M 62 72 Q 74 63 86 71 M 138 72 Q 126 63 114 71',
    eyesHighlight: 'M 66.5 72.5 A 3.8 4.1 0 1 0 74.1 72.5 A 3.8 4.1 0 1 0 66.5 72.5 Z M 116.5 72.5 A 3.8 4.1 0 1 0 124.1 72.5 A 3.8 4.1 0 1 0 116.5 72.5 Z M 77.5 82.5 A 1.7 1.7 0 1 0 80.9 82.5 A 1.7 1.7 0 1 0 77.5 82.5 Z M 127.5 82.5 A 1.7 1.7 0 1 0 130.9 82.5 A 1.7 1.7 0 1 0 127.5 82.5 Z',
    eyesHappy: 'M 65 81 Q 75 68 85 81 M 115 81 Q 125 68 135 81',
    eyesClosed: 'M 65 80 Q 75 87 85 80 M 115 80 Q 125 87 135 80',
    noseCat: 'M 95.5 89.5 Q 100 87 104.5 89.5 Q 102.2 93.8 100 93.8 Q 97.8 93.8 95.5 89.5 Z',
    noseDog: 'M 93.5 88.5 Q 100 85 106.5 88.5 Q 104 94.5 100 94.5 Q 96 94.5 93.5 88.5 Z',
    noseHighlight: 'M 97.2 88.8 A 1.3 0.9 0 1 0 99.8 88.8 A 1.3 0.9 0 1 0 97.2 88.8 Z',
    mouthNeutral: 'M 91 97 Q 95.5 102 100 96 Q 104.5 102 109 97',
    mouthSmile: 'M 88.5 96 Q 94.8 105 100 96 Q 105.2 105 111.5 96',
    mouthTongue: 'M 95.5 100 Q 100 108.5 104.5 100 Z',
    mouthChew: 'M 95 100 A 5 4.2 0 1 0 105 100 A 5 4.2 0 1 0 95 100 Z',
    fxHeart: 'M 166 46 C 156 39 154 31 159 27 C 162 24 165 26 166 29 C 167 26 170 24 173 27 C 178 31 176 39 166 46 Z',
    fxCrumbs: 'M 81 105 A 2.8 2.4 0 1 0 86.6 105 A 2.8 2.4 0 1 0 81 105 Z M 113 106 A 2.6 2.2 0 1 0 118.2 106 A 2.6 2.2 0 1 0 113 106 Z M 87 112 A 2 2 0 1 0 91 112 A 2 2 0 1 0 87 112 Z M 109 112 A 2.2 1.8 0 1 0 113.4 112 A 2.2 1.8 0 1 0 109 112 Z',
    fxBubbles: 'M 34 74 A 8 8 0 1 0 50 74 A 8 8 0 1 0 34 74 Z M 150 66 A 10 10 0 1 0 170 66 A 10 10 0 1 0 150 66 Z M 142 94 A 6 6 0 1 0 154 94 A 6 6 0 1 0 142 94 Z M 44 104 A 5 5 0 1 0 54 104 A 5 5 0 1 0 44 104 Z',
    fxSparkle: 'M 34 26 Q 34 34 42 34 Q 34 34 34 42 Q 34 34 26 34 Q 34 34 34 26 Z M 166 52 Q 166 58 172 58 Q 166 58 166 64 Q 166 58 160 58 Q 166 58 166 52 Z',
    fxZzz: 'M 155 36 L 165 36 L 155 46 L 165 46 M 167 22 L 179 22 L 167 34 L 179 34 M 178 10 L 191 10 L 178 22 L 191 22'
  };

  const PRESETS = [
    { id: 'cat_tabby_grey', name: 'Grey Tabby', defaultName: 'Meow', species: 'cat', fur: '#838996', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#474C57', iris: '#3E3B46', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'TABBY', collar: false },
    { id: 'cat_tabby_ginger', name: 'Ginger Tabby', defaultName: 'Mew', species: 'cat', fur: '#F4B183', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#D97B48', iris: '#4B7A47', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'TABBY', collar: true },
    { id: 'cat_tuxedo', name: 'Tuxedo', defaultName: 'Oreo', species: 'cat', fur: '#363A44', belly: '#FFFFFF', outline: '#1E1D24', cheeks: '#F29CA3', accent: '#FFD166', marking: '#363A44', iris: '#4CAF50', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: true },
    { id: 'cat_calico', name: 'Calico', defaultName: 'Patches', species: 'cat', fur: '#FFF8EE', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#E68A4C', iris: '#5A4332', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'SPOTS', collar: false },
    { id: 'cat_siamese', name: 'Siamese', defaultName: 'Mochi', species: 'cat', fur: '#F3E4D0', belly: '#FFFDF8', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#6B4B3A', iris: '#4FA8E8', nose: '#5C3B2E', ear: 'CAT', tail: 'CAT', mark: 'PUG_MASK', collar: true },
    { id: 'cat_russian_blue', name: 'Russian Blue', defaultName: 'Luna', species: 'cat', fur: '#8FA2B8', belly: '#DCE4EE', outline: '#272C36', cheeks: '#F29CA3', accent: '#FFD166', marking: '#63768D', iris: '#66BB6A', nose: '#5C6470', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: false },
    { id: 'cat_ragdoll', name: 'Ragdoll', defaultName: 'Cloud', species: 'cat', fur: '#FAF2E8', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#917A6D', iris: '#5AB4EB', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'PUG_MASK', collar: false },
    { id: 'cat_bengal', name: 'Bengal', defaultName: 'Leo', species: 'cat', fur: '#E6AC5B', belly: '#FFF4DE', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#7A471E', iris: '#5C8D3E', nose: '#C96D5B', ear: 'CAT', tail: 'CAT', mark: 'SPOTS', collar: false },
    { id: 'cat_void', name: 'Midnight Cat', defaultName: 'Salem', species: 'cat', fur: '#2E2A38', belly: '#433E52', outline: '#15131B', cheeks: '#E57A87', accent: '#FFD166', marking: '#1E1B26', iris: '#FFCA3A', nose: '#4B4357', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: true },
    { id: 'cat_persian', name: 'Snow Persian', defaultName: 'Pearl', species: 'cat', fur: '#FFFFFF', belly: '#FFF7F2', outline: '#3B3438', cheeks: '#F4A6AE', accent: '#FFD166', marking: '#E8DDD6', iris: '#5CB8E4', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: true },
    { id: 'dog_shiba', name: 'Shiba Inu', defaultName: 'Biscuit', species: 'dog', fur: '#E59148', belly: '#FFF7EC', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#C46C28', iris: '#3B281B', nose: '#2D2A32', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: true },
    { id: 'dog_corgi', name: 'Corgi', defaultName: 'Waffles', species: 'dog', fur: '#EDA655', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#D18232', iris: '#3E291C', nose: '#2D2A32', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: false },
    { id: 'dog_golden', name: 'Golden Pup', defaultName: 'Sunny', species: 'dog', fur: '#F3C36B', belly: '#FFF6DE', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#D9A348', iris: '#422E1E', nose: '#332419', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'NONE', collar: true },
    { id: 'dog_husky', name: 'Husky', defaultName: 'Koda', species: 'dog', fur: '#758294', belly: '#FFFFFF', outline: '#242933', cheeks: '#F29CA3', accent: '#5BC0F8', marking: '#4A5463', iris: '#5BC0F8', nose: '#242933', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: false },
    { id: 'dog_beagle', name: 'Beagle', defaultName: 'Bagel', species: 'dog', fur: '#D28B52', belly: '#FFFDF8', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#53392A', iris: '#3A271C', nose: '#2D2A32', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'SPOTS', collar: false },
    { id: 'dog_pug', name: 'Pug', defaultName: 'Pudge', species: 'dog', fur: '#E7CFAF', belly: '#F7ECE0', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#463B36', iris: '#322925', nose: '#2D2A32', ear: 'DOG_BUTTON', tail: 'DOG_CURL', mark: 'PUG_MASK', collar: true },
    { id: 'dog_dalmatian', name: 'Dalmatian', defaultName: 'Pepper', species: 'dog', fur: '#FFFFFF', belly: '#FFFDFB', outline: '#262429', cheeks: '#F29CA3', accent: '#FF6B6B', marking: '#2A2729', iris: '#2A2729', nose: '#262429', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'SPOTS', collar: true },
    { id: 'dog_frenchie', name: 'Frenchie', defaultName: 'Louie', species: 'dog', fur: '#EEDEC9', belly: '#FFF9F2', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#5FA8D3', marking: '#5D524D', iris: '#362E2B', nose: '#2D2A32', ear: 'DOG_BUTTON', tail: 'DOG_CURL', mark: 'PUG_MASK', collar: false },
    { id: 'dog_choco_lab', name: 'Choco Lab', defaultName: 'Cocoa', species: 'dog', fur: '#85553B', belly: '#A87456', outline: '#261B15', cheeks: '#E58F94', accent: '#FFD166', marking: '#5D3926', iris: '#311D13', nose: '#261B15', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'NONE', collar: true },
    { id: 'dog_samoyed', name: 'Samoyed', defaultName: 'Marshmallow', species: 'dog', fur: '#FFFFFF', belly: '#FFF9F6', outline: '#352F33', cheeks: '#F4A6AE', accent: '#FFD166', marking: '#EBE4DE', iris: '#3C3330', nose: '#352F33', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: true }
  ];

  function svgEl(tag, attrs = {}) {
    const el = document.createElementNS(SVG_NS, tag);
    for (const [k, v] of Object.entries(attrs)) {
      el.setAttribute(k, String(v));
    }
    return el;
  }

  function populatePetSvg(svgRoot, preset, mood = 'happy') {
    const frag = document.createDocumentFragment();
    const tailPath = preset.tail === 'DOG_CURL'
      ? PET_PATHS.tailCurl
      : preset.tail === 'DOG_WAG'
        ? PET_PATHS.tailWag
        : PET_PATHS.tailCat;

    const earOuter = preset.ear === 'DOG_POINTED'
      ? PET_PATHS.earsDogPointed
      : preset.ear === 'DOG_FLOPPY'
        ? PET_PATHS.earsDogFloppy
        : preset.ear === 'DOG_BUTTON'
          ? PET_PATHS.earsDogButton
          : PET_PATHS.earsCat;

    const earInner = preset.ear === 'DOG_POINTED'
      ? PET_PATHS.earsDogPointedInner
      : preset.ear === 'CAT'
        ? PET_PATHS.earsCatInner
        : '';

    const nosePath = preset.species === 'dog' ? PET_PATHS.noseDog : PET_PATHS.noseCat;

    frag.appendChild(svgEl('path', { d: PET_PATHS.shadow, fill: 'rgba(45, 42, 50, 0.16)' }));

    const tailG = svgEl('g', { class: 'mw-pet-tail' });
    tailG.appendChild(svgEl('path', {
      d: tailPath,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '4.8',
      'stroke-linejoin': 'round'
    }));
    frag.appendChild(tailG);

    frag.appendChild(svgEl('path', {
      d: PET_PATHS.backPaws,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '4.4',
      'stroke-linejoin': 'round'
    }));
    frag.appendChild(svgEl('path', { d: PET_PATHS.pawSocks, fill: preset.belly }));

    const bodyG = svgEl('g', { class: 'mw-pet-body' });
    bodyG.appendChild(svgEl('path', {
      d: PET_PATHS.body,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '5',
      'stroke-linejoin': 'round'
    }));
    bodyG.appendChild(svgEl('path', { d: PET_PATHS.belly, fill: preset.belly }));
    bodyG.appendChild(svgEl('path', { d: PET_PATHS.chinShadow, fill: preset.outline, 'fill-opacity': '0.12' }));
    if (preset.collar) {
      bodyG.appendChild(svgEl('path', {
        d: PET_PATHS.collar,
        fill: 'none',
        stroke: preset.accent,
        'stroke-width': '5',
        'stroke-linecap': 'round'
      }));
      bodyG.appendChild(svgEl('path', {
        d: PET_PATHS.collarBell,
        fill: '#FFD166',
        stroke: preset.outline,
        'stroke-width': '2.4'
      }));
    }
    bodyG.appendChild(svgEl('path', {
      d: PET_PATHS.frontPaws,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '4.4',
      'stroke-linejoin': 'round'
    }));
    frag.appendChild(bodyG);

    const headG = svgEl('g', { class: 'mw-pet-head' });
    const earsG = svgEl('g', { class: 'mw-pet-ears' });
    earsG.appendChild(svgEl('path', {
      d: earOuter,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '5',
      'stroke-linejoin': 'round'
    }));
    if (earInner) {
      earsG.appendChild(svgEl('path', { d: earInner, fill: preset.cheeks, 'fill-opacity': '0.65' }));
    }
    headG.appendChild(earsG);

    headG.appendChild(svgEl('path', {
      d: PET_PATHS.head,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '5',
      'stroke-linejoin': 'round'
    }));
    headG.appendChild(svgEl('path', { d: PET_PATHS.headHighlight, fill: '#FFFFFF', 'fill-opacity': '0.28' }));

    if (preset.mark === 'SPOTS') {
      headG.appendChild(svgEl('path', { d: PET_PATHS.markSpots, fill: preset.marking }));
    } else if (preset.mark === 'PUG_MASK') {
      headG.appendChild(svgEl('path', { d: PET_PATHS.markMask, fill: preset.marking, 'fill-opacity': '0.88' }));
    }

    headG.appendChild(svgEl('path', { d: PET_PATHS.muzzle, fill: preset.belly }));
    if (preset.mark === 'TABBY') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.markTabby,
        fill: 'none',
        stroke: preset.marking,
        'stroke-width': '3.6',
        'stroke-linecap': 'round'
      }));
    }
    headG.appendChild(svgEl('path', { d: PET_PATHS.cheeks, fill: preset.cheeks, 'fill-opacity': '0.72' }));

    if (mood === 'happy' || mood === 'petting') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.eyesHappy,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '5.2',
        'stroke-linecap': 'round'
      }));
    } else if (mood === 'eating' || mood === 'sleep') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.eyesClosed,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '4.6',
        'stroke-linecap': 'round'
      }));
    } else {
      headG.appendChild(svgEl('path', { d: PET_PATHS.eyesOpen, fill: preset.outline }));
      headG.appendChild(svgEl('path', { d: PET_PATHS.eyesIris, fill: preset.iris }));
      headG.appendChild(svgEl('path', { d: PET_PATHS.eyesHighlight, fill: '#FFFFFF' }));
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.eyesLash,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '3.2',
        'stroke-linecap': 'round'
      }));
    }

    headG.appendChild(svgEl('path', { d: nosePath, fill: preset.nose }));
    headG.appendChild(svgEl('path', { d: PET_PATHS.noseHighlight, fill: '#FFFFFF' }));

    if (mood === 'eating') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthChew,
        fill: '#F28B96',
        stroke: preset.outline,
        'stroke-width': '3.2'
      }));
    } else if (mood === 'sleep' || mood === 'neutral') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthNeutral,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '3.8',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round'
      }));
    } else {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthSmile,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '3.8',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round'
      }));
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthTongue,
        fill: '#F28B96',
        stroke: preset.outline,
        'stroke-width': '2.4'
      }));
    }

    frag.appendChild(headG);

    if (mood === 'petting' || mood === 'happy') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxHeart,
        fill: preset.cheeks,
        stroke: preset.outline,
        'stroke-width': '2.8'
      }));
    } else if (mood === 'eating') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxCrumbs,
        fill: '#D97B48',
        stroke: preset.outline,
        'stroke-width': '2'
      }));
    } else if (mood === 'clean') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxBubbles,
        fill: '#D8F3FF',
        'fill-opacity': '0.85',
        stroke: '#5FA8D3',
        'stroke-width': '2.8'
      }));
    } else if (mood === 'ball') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxSparkle,
        fill: preset.accent
      }));
    } else if (mood === 'sleep') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxZzz,
        fill: 'none',
        stroke: '#5FA8D3',
        'stroke-width': '3.2',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round'
      }));
    }

    svgRoot.replaceChildren(frag);
  }

  const phoneEl = document.getElementById('hero-phone');
  const stagePetEl = document.getElementById('hero-pet-svg');
  const roamerSvgEl = document.getElementById('overlay-roamer-svg');
  const roamerWrapEl = document.getElementById('overlay-roamer');
  const moodTagEl = document.getElementById('pet-mood-tag');
  const titleEl = document.getElementById('hero-pet-title');
  const skyBtn = document.getElementById('toggle-sky-btn');
  const breedStrip = document.getElementById('hero-breed-strip');
  const catalogGrid = document.getElementById('breed-grid');
  const tabCats = document.getElementById('tab-cats');
  const tabDogs = document.getElementById('tab-dogs');
  const meadowBgSvg = document.getElementById('meadow-bg-svg');

  const statBars = {
    hunger: { val: 85, fill: document.getElementById('bar-hunger'), num: document.getElementById('val-hunger') },
    happy: { val: 90, fill: document.getElementById('bar-happy'), num: document.getElementById('val-happy') },
    energy: { val: 80, fill: document.getElementById('bar-energy'), num: document.getElementById('val-energy') },
    clean: { val: 88, fill: document.getElementById('bar-clean'), num: document.getElementById('val-clean') }
  };

  let activePreset = PRESETS[0];
  let activeMood = 'happy';
  let activeSpeciesFilter = 'cat';
  let isNight = false;
  const moodNames = {
    happy: 'Happy',
    petting: 'Purring',
    eating: 'Snack time',
    ball: 'Playful',
    clean: 'Fresh & clean',
    sleep: 'Napping'
  };

  const prefersReduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const clampStat = n => Math.max(10, Math.min(100, n));

  function updateStatDisplay() {
    for (const key of Object.keys(statBars)) {
      const s = statBars[key];
      if (s.fill) s.fill.style.width = `${s.val}%`;
      if (s.num) s.num.textContent = `${s.val}`;
    }
    if (moodTagEl) {
      moodTagEl.textContent = moodNames[activeMood] || 'Happy';
    }
  }

  function renderMeadowScene() {
    if (!meadowBgSvg) return;
    const frag = document.createDocumentFragment();
    if (isNight) {
      frag.appendChild(svgEl('path', {
        d: 'M 172 24 C 154 24 146 40 153 54 C 160 66 176 66 184 56 C 172 60 162 52 162 40 C 162 32 166 26 172 24 Z',
        fill: '#FFE699'
      }));
      frag.appendChild(svgEl('path', {
        d: 'M 34 32 Q 34 37 39 37 Q 34 37 34 42 Q 34 37 29 37 Q 34 37 34 32 Z M 76 52 Q 76 56 80 56 Q 76 56 76 60 Q 76 56 72 56 Q 76 56 76 52 Z M 118 28 Q 118 33 123 33 Q 118 33 118 38 Q 118 33 113 33 Q 118 33 118 28 Z',
        fill: '#FFF8D6'
      }));
      frag.appendChild(svgEl('path', { d: 'M 0 144 Q 55 122 108 140 Q 158 156 200 134 L 200 300 L 0 300 Z', fill: '#24304E' }));
      frag.appendChild(svgEl('path', { d: 'M 0 146 L 200 146 L 200 151 L 0 151 Z M 0 158 L 200 158 L 200 163 L 0 163 Z', fill: '#3E4C6E' }));
      frag.appendChild(svgEl('path', { d: 'M 0 162 Q 68 148 132 164 Q 170 174 200 160 L 200 300 L 0 300 Z', fill: '#2F3E62' }));
      frag.appendChild(svgEl('path', { d: 'M 26 186 Q 100 176 174 186 Q 184 226 174 268 Q 100 278 26 268 Q 16 226 26 186 Z', fill: '#39486E' }));
    } else {
      frag.appendChild(svgEl('path', { d: 'M 140 44 A 26 26 0 1 0 192 44 A 26 26 0 1 0 140 44 Z', fill: 'rgba(255,230,153,0.45)' }));
      frag.appendChild(svgEl('path', { d: 'M 148 44 A 18 18 0 1 0 184 44 A 18 18 0 1 0 148 44 Z', fill: '#FFD166' }));
      frag.appendChild(svgEl('path', {
        d: 'M 20 58 A 10 9 0 0 1 36 50 A 13 11 0 0 1 60 52 A 9 8 0 0 1 70 64 L 20 64 Z M 102 78 A 8 7 0 0 1 116 72 A 10 9 0 0 1 134 74 A 8 7 0 0 1 142 84 L 102 84 Z',
        fill: '#FFFFFF',
        'fill-opacity': '0.9'
      }));
      frag.appendChild(svgEl('path', { d: 'M 0 144 Q 55 122 108 140 Q 158 156 200 134 L 200 300 L 0 300 Z', fill: '#BAE09B' }));
      frag.appendChild(svgEl('path', { d: 'M 0 146 L 200 146 L 200 151 L 0 151 Z M 0 158 L 200 158 L 200 163 L 0 163 Z', fill: '#DAB68C' }));
      frag.appendChild(svgEl('path', {
        d: 'M 10 138 Q 14 132 18 138 L 18 168 L 10 168 Z M 42 138 Q 46 132 50 138 L 50 168 L 42 168 Z M 74 138 Q 78 132 82 138 L 82 168 L 74 168 Z M 118 138 Q 122 132 126 138 L 126 168 L 118 168 Z M 150 138 Q 154 132 158 138 L 158 168 L 150 168 Z M 182 138 Q 186 132 190 138 L 190 168 L 182 168 Z',
        fill: '#E7C7A1'
      }));
      frag.appendChild(svgEl('path', { d: 'M 0 162 Q 68 148 132 164 Q 170 174 200 160 L 200 300 L 0 300 Z', fill: '#D2ECC0' }));
      frag.appendChild(svgEl('path', { d: 'M 26 186 Q 100 176 174 186 Q 184 226 174 268 Q 100 278 26 268 Q 16 226 26 186 Z', fill: '#F9E5C8' }));
    }
    meadowBgSvg.replaceChildren(frag);
  }

  let idleTimeline = null;
  function bindPetMotion() {
    if (idleTimeline) {
      idleTimeline.kill();
      idleTimeline = null;
    }
    if (prefersReduced || typeof window.gsap === 'undefined' || !stagePetEl) return;
    const g = window.gsap;
    const body = stagePetEl.querySelector('.mw-pet-body');
    const tail = stagePetEl.querySelector('.mw-pet-tail');
    const head = stagePetEl.querySelector('.mw-pet-head');
    const fx = stagePetEl.querySelector('.mw-fx');
    idleTimeline = g.timeline({ repeat: -1, yoyo: true });
    if (body) {
      g.set(body, { transformOrigin: '100px 156px' });
      idleTimeline.to(body, { scaleY: 1.04, duration: 1.25, ease: 'sine.inOut' }, 0);
    }
    if (head) {
      g.set(head, { transformOrigin: '100px 108px' });
      idleTimeline.to(head, { y: -1.8, rotation: 1.6, duration: 1.25, ease: 'sine.inOut' }, 0);
    }
    if (tail) {
      g.set(tail, { transformOrigin: '120px 144px' });
      idleTimeline.to(tail, { rotation: 8, duration: 0.9, ease: 'sine.inOut' }, 0);
    }
    if (fx) {
      g.fromTo(fx, { y: 4, opacity: 0.4 }, { y: -6, opacity: 1, duration: 0.9, repeat: -1, yoyo: true, ease: 'sine.inOut' });
    }
  }

  function renderPets() {
    if (stagePetEl) {
      populatePetSvg(stagePetEl, activePreset, activeMood);
    }
    if (roamerSvgEl) {
      populatePetSvg(roamerSvgEl, activePreset, 'neutral');
    }
    if (titleEl) {
      titleEl.textContent = `${activePreset.defaultName} · ${activePreset.name}`;
    }
    bindPetMotion();
  }

  function renderQuickChips() {
    if (!breedStrip) return;
    const ids = ['cat_tabby_grey', 'cat_tabby_ginger', 'cat_calico', 'dog_shiba', 'dog_corgi', 'dog_samoyed'];
    const frag = document.createDocumentFragment();
    ids.forEach(id => {
      const p = PRESETS.find(item => item.id === id);
      if (!p) return;
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `chip${p.id === activePreset.id ? ' is-active' : ''}`;
      btn.textContent = p.name;
      btn.addEventListener('click', () => {
        activePreset = p;
        renderPets();
        renderQuickChips();
        renderBreedGrid();
      });
      frag.appendChild(btn);
    });
    breedStrip.replaceChildren(frag);
  }

  function renderBreedGrid() {
    if (!catalogGrid) return;
    const list = PRESETS.filter(p => p.species === activeSpeciesFilter);
    const frag = document.createDocumentFragment();
    list.forEach(p => {
      const card = document.createElement('button');
      card.type = 'button';
      card.className = `breed-card${p.id === activePreset.id ? ' is-selected' : ''}`;
      card.setAttribute('aria-label', `Select ${p.name}, default name ${p.defaultName}`);

      const previewSvg = svgEl('svg', { viewBox: '0 0 200 200', 'aria-hidden': 'true' });
      populatePetSvg(previewSvg, p, 'neutral');

      const nameSpan = document.createElement('span');
      nameSpan.className = 'breed-card__name';
      nameSpan.textContent = p.name;

      const subSpan = document.createElement('span');
      subSpan.className = 'breed-card__sub';
      subSpan.textContent = `Default: ${p.defaultName}`;

      card.appendChild(previewSvg);
      card.appendChild(nameSpan);
      card.appendChild(subSpan);
      card.addEventListener('click', () => {
        activePreset = p;
        renderPets();
        renderQuickChips();
        renderBreedGrid();
      });
      frag.appendChild(card);
    });
    catalogGrid.replaceChildren(frag);
  }

  document.querySelectorAll('[data-pet-action]').forEach(btn => {
    btn.addEventListener('click', () => {
      const action = btn.getAttribute('data-pet-action');
      document.querySelectorAll('[data-pet-action]').forEach(el => el.setAttribute('aria-pressed', el === btn ? 'true' : 'false'));
      if (action === 'feed') {
        activeMood = 'eating';
        statBars.hunger.val = clampStat(statBars.hunger.val + 18);
      } else if (action === 'pet') {
        activeMood = 'petting';
        statBars.happy.val = clampStat(statBars.happy.val + 8);
      } else if (action === 'ball') {
        activeMood = 'ball';
        statBars.happy.val = clampStat(statBars.happy.val + 15);
        statBars.energy.val = clampStat(statBars.energy.val - 8);
        statBars.hunger.val = clampStat(statBars.hunger.val - 3);
      } else if (action === 'clean') {
        activeMood = 'clean';
        statBars.clean.val = clampStat(statBars.clean.val + 25);
      } else if (action === 'sleep') {
        activeMood = 'sleep';
        statBars.energy.val = clampStat(statBars.energy.val + 20);
      }
      updateStatDisplay();
      renderPets();
    });
  });

  if (stagePetEl) {
    stagePetEl.addEventListener('click', () => {
      activeMood = 'petting';
      statBars.happy.val = clampStat(statBars.happy.val + 5);
      updateStatDisplay();
      renderPets();
    });
  }

  if (skyBtn && phoneEl) {
    skyBtn.addEventListener('click', () => {
      isNight = !isNight;
      phoneEl.classList.toggle('is-night', isNight);
      skyBtn.textContent = isNight ? 'Night' : 'Day';
      skyBtn.setAttribute('aria-pressed', isNight ? 'true' : 'false');
      renderMeadowScene();
    });
  }

  if (tabCats && tabDogs) {
    const syncTabs = species => {
      activeSpeciesFilter = species;
      tabCats.classList.toggle('is-active', species === 'cat');
      tabDogs.classList.toggle('is-active', species === 'dog');
      tabCats.setAttribute('aria-selected', species === 'cat' ? 'true' : 'false');
      tabDogs.setAttribute('aria-selected', species === 'dog' ? 'true' : 'false');
      renderBreedGrid();
    };
    tabCats.addEventListener('click', () => syncTabs('cat'));
    tabDogs.addEventListener('click', () => syncTabs('dog'));
  }

  function initMotionAndScroll() {
    if (prefersReduced) return;
    const g = window.gsap;
    if (g && typeof window.ScrollTrigger !== 'undefined') {
      g.registerPlugin(window.ScrollTrigger);
    }
    if (typeof window.Lenis === 'function') {
      const lenis = new window.Lenis({ duration: 1.0, smoothWheel: true });
      if (typeof window.ScrollTrigger !== 'undefined') {
        lenis.on('scroll', window.ScrollTrigger.update);
      }
      if (g) {
        g.ticker.add(time => lenis.raf(time * 1000));
        g.ticker.lagSmoothing(0);
      } else {
        const raf = t => {
          lenis.raf(t);
          requestAnimationFrame(raf);
        };
        requestAnimationFrame(raf);
      }
      document.querySelectorAll('a[href^="#"]').forEach(link => {
        link.addEventListener('click', e => {
          const href = link.getAttribute('href');
          if (!href || href.length < 2) return;
          const target = document.getElementById(href.slice(1));
          if (!target) return;
          e.preventDefault();
          lenis.scrollTo(target, { offset: -72 });
        });
      });
    }

    if (g && roamerWrapEl) {
      const roamTl = g.timeline({ repeat: -1 });
      roamTl
        .set(roamerWrapEl, { scaleX: 1 })
        .to(roamerWrapEl, { x: 180, duration: 3.4, ease: 'sine.inOut' })
        .to(roamerWrapEl, { y: -8, duration: 0.25, yoyo: true, repeat: 1, ease: 'power1.out' })
        .set(roamerWrapEl, { scaleX: -1 })
        .to(roamerWrapEl, { x: 12, duration: 3.4, ease: 'sine.inOut' })
        .set(roamerWrapEl, { scaleX: 1 });
    }

    if (g && typeof window.ScrollTrigger !== 'undefined') {
      g.from('.setup-card', {
        y: 20,
        opacity: 0,
        duration: 0.55,
        stagger: 0.1,
        ease: 'power2.out',
        clearProps: 'transform,opacity',
        scrollTrigger: {
          trigger: '#setup-guide',
          start: 'top 80%',
          once: true
        }
      });
    }
  }

  renderMeadowScene();
  updateStatDisplay();
  renderPets();
  renderQuickChips();
  renderBreedGrid();
  initMotionAndScroll();
})();
